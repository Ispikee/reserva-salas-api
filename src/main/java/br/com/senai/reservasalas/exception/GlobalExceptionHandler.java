package br.com.senai.reservasalas.exception;

import br.com.senai.reservasalas.dto.ErroResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * TRATAMENTO GLOBAL DE ERROS.
 *
 * <p>{@code @RestControllerAdvice} faz esta classe "escutar" as exceções lançadas
 * por QUALQUER controller (ou pelo service chamado por ele). Cada método
 * {@code @ExceptionHandler(Tipo.class)} captura um tipo de exceção e devolve a
 * resposta HTTP correspondente.</p>
 *
 * <p>Vantagens:</p>
 * <ul>
 *   <li>nenhum try/catch espalhado nos controllers;</li>
 *   <li>o service só lança exceções "de negócio", sem saber de HTTP;</li>
 *   <li>situações previstas no enunciado NUNCA viram 500 (erro interno).</li>
 * </ul>
 *
 * <p>Resumo dos códigos:</p>
 * <pre>
 *  400 Bad Request          -> dados obrigatórios faltando/inválidos, JSON mal formado,
 *                              parâmetro com tipo errado (ex.: /salas/abc, ?status=XYZ)
 *  401 Unauthorized         -> sem credenciais / credenciais inválidas (tratado pelo Spring Security)
 *  404 Not Found            -> sala ou reserva inexistente
 *  405 Method Not Allowed   -> método HTTP não suportado na rota
 *  409 Conflict             -> conflito de horário; cancelar reserva cancelada/concluída
 *  422 Unprocessable Entity -> sala inativa, capacidade excedida, período inválido
 *  500 Internal Server Error-> erro inesperado (bug)
 * </pre>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ---------------------------------------------------------------------
    // Exceções da NOSSA aplicação (lançadas pelos services)
    // ---------------------------------------------------------------------

    /** Sala ou reserva não encontrada -> 404. */
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponseDTO> tratarNaoEncontrado(RecursoNaoEncontradoException ex,
                                                               HttpServletRequest request) {
        return montarResposta(HttpStatus.NOT_FOUND, ex.getMessage(), request, null);
    }

    /** Sala inativa, capacidade excedida, período inválido -> 422. */
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponseDTO> tratarRegraNegocio(RegraNegocioException ex,
                                                              HttpServletRequest request) {
        return montarResposta(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), request, null);
    }

    /** Conflito de horário, cancelar reserva já cancelada/concluída -> 409. */
    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroResponseDTO> tratarConflito(ConflitoException ex,
                                                          HttpServletRequest request) {
        return montarResposta(HttpStatus.CONFLICT, ex.getMessage(), request, null);
    }

    // ---------------------------------------------------------------------
    // Exceções lançadas pelo PRÓPRIO SPRING
    // ---------------------------------------------------------------------

    /**
     * Falha nas anotações de validação do DTO (@NotBlank, @Email, @Positive...)
     * quando o controller usa {@code @Valid}. -> 400 com a lista de campos inválidos.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponseDTO> tratarValidacao(MethodArgumentNotValidException ex,
                                                           HttpServletRequest request) {
        // LinkedHashMap mantém a ordem em que os erros foram encontrados
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(erro -> campos.putIfAbsent(erro.getField(), erro.getDefaultMessage()));

        return montarResposta(HttpStatus.BAD_REQUEST,
                "Dados inválidos. Verifique os campos informados.", request, campos);
    }

    /**
     * Corpo da requisição ilegível -> 400. Acontece quando:
     * <ul>
     *   <li>o JSON está mal formado (vírgula sobrando, chave sem aspas...);</li>
     *   <li>o corpo não foi enviado em um POST/PUT;</li>
     *   <li>um campo tem tipo errado: "capacidade": "doze", data "10/12/2026"...</li>
     * </ul>
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponseDTO> tratarCorpoInvalido(HttpMessageNotReadableException ex,
                                                               HttpServletRequest request) {
        return montarResposta(HttpStatus.BAD_REQUEST,
                "Corpo da requisição inválido ou mal formatado. Verifique o JSON, os tipos dos campos "
                        + "e o formato das datas (ex.: 2026-12-10T14:00:00).",
                request, null);
    }

    /**
     * Parâmetro de rota ou de consulta com tipo errado -> 400.
     * Ex.: GET /salas/abc  (id deveria ser número)
     *      GET /reservas?status=XYZ  (não é AGENDADA, CANCELADA nem CONCLUIDA)
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponseDTO> tratarTipoParametro(MethodArgumentTypeMismatchException ex,
                                                               HttpServletRequest request) {
        String mensagem = "Valor inválido para o parâmetro '" + ex.getName() + "': " + ex.getValue();
        return montarResposta(HttpStatus.BAD_REQUEST, mensagem, request, null);
    }

    /** Método HTTP não suportado na rota (ex.: DELETE /salas) -> 405. */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResponseDTO> tratarMetodoNaoSuportado(HttpRequestMethodNotSupportedException ex,
                                                                    HttpServletRequest request) {
        return montarResposta(HttpStatus.METHOD_NOT_ALLOWED,
                "Método " + ex.getMethod() + " não é suportado nesta rota.", request, null);
    }

    /** Rota inexistente (ex.: GET /salinhas) -> 404. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResponseDTO> tratarRotaInexistente(NoResourceFoundException ex,
                                                                 HttpServletRequest request) {
        return montarResposta(HttpStatus.NOT_FOUND, "Rota não encontrada.", request, null);
    }

    /**
     * "Rede de segurança": qualquer outra exceção não prevista -> 500.
     * Não devolvemos a mensagem técnica para o cliente (pode expor detalhes
     * internos); ela vai só para o log do servidor.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponseDTO> tratarErroInesperado(Exception ex, HttpServletRequest request) {
        log.error("Erro inesperado ao processar {} {}", request.getMethod(), request.getRequestURI(), ex);
        return montarResposta(HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno inesperado. Tente novamente mais tarde.", request, null);
    }

    // ---------------------------------------------------------------------
    // Método auxiliar para não repetir a montagem da resposta em todo handler
    // ---------------------------------------------------------------------
    private ResponseEntity<ErroResponseDTO> montarResposta(HttpStatus status, String mensagem,
                                                           HttpServletRequest request,
                                                           Map<String, String> campos) {
        ErroResponseDTO corpo = new ErroResponseDTO(
                LocalDateTime.now(),
                status.value(),            // ex.: 404
                status.getReasonPhrase(),  // ex.: "Not Found"
                mensagem,
                request.getRequestURI(),
                campos
        );
        return ResponseEntity.status(status).body(corpo);
    }
}
