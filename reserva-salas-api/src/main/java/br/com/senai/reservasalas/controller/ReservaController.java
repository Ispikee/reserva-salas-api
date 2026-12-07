package br.com.senai.reservasalas.controller;

import br.com.senai.reservasalas.dto.CancelamentoResponseDTO;
import br.com.senai.reservasalas.dto.ReservaListagemDTO;
import br.com.senai.reservasalas.dto.ReservaRequestDTO;
import br.com.senai.reservasalas.dto.ReservaResponseDTO;
import br.com.senai.reservasalas.entity.StatusReserva;
import br.com.senai.reservasalas.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * CONTROLLER de Reservas.
 *
 * <pre>
 *  POST  /reservas                      -> 201 Created  (cadastrar)
 *  GET   /reservas[?salaId=&status=]    -> 200 OK       (listar com filtros opcionais)
 *  GET   /reservas/{id}                 -> 200 OK       (buscar)
 *  PUT   /reservas/{id}                 -> 200 OK       (atualizar)
 *  PATCH /reservas/{id}/cancelamento    -> 200 OK       (cancelar)
 * </pre>
 */
@RestController
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    /**
     * 5. CADASTRAR UMA RESERVA
     * POST + 201 Created + cabeçalho Location (mesma lógica do cadastro de sala).
     */
    @PostMapping
    public ResponseEntity<ReservaResponseDTO> cadastrar(@Valid @RequestBody ReservaRequestDTO dto) {
        ReservaResponseDTO reservaCriada = reservaService.cadastrar(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(reservaCriada.id())
                .toUri();

        return ResponseEntity.created(location).body(reservaCriada);
    }

    /**
     * 6. LISTAR AS RESERVAS
     *
     * <p>{@code @RequestParam(required = false)}: parâmetros de CONSULTA opcionais
     * (vêm depois do "?" na URL). Quando não são enviados, chegam como null.</p>
     *
     * <p>O Spring converte o texto "AGENDADA" direto para o enum StatusReserva.
     * Valor inválido (ex.: ?status=XYZ) -> MethodArgumentTypeMismatchException -> 400.</p>
     *
     * <p>Por que parâmetro de CONSULTA e não de ROTA? Porque filtros são opcionais
     * e combináveis; parâmetros de rota identificam UM recurso específico (ex.: /reservas/1).</p>
     */
    @GetMapping
    public ResponseEntity<List<ReservaListagemDTO>> listar(
            @RequestParam(required = false) Long salaId,
            @RequestParam(required = false) StatusReserva status) {
        return ResponseEntity.ok(reservaService.listar(salaId, status));
    }

    /** 7. BUSCAR UMA RESERVA PELO IDENTIFICADOR (404 se não existir). */
    @GetMapping("/{id}")
    public ResponseEntity<ReservaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.buscarPorId(id));
    }

    /**
     * 8. ATUALIZAR UMA RESERVA
     *
     * <p>PUT porque o cliente envia a representação COMPLETA dos dados editáveis
     * (todos os campos obrigatórios) e ela SUBSTITUI os dados atuais.
     * PUT também é idempotente: enviar a mesma requisição 2x dá o mesmo resultado.
     * Responde 200 OK com a reserva atualizada.</p>
     *
     * <p>O id vem da URL (@PathVariable), não do corpo — assim ele é preservado.</p>
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReservaResponseDTO> atualizar(@PathVariable Long id,
                                                        @Valid @RequestBody ReservaRequestDTO dto) {
        return ResponseEntity.ok(reservaService.atualizar(id, dto));
    }

    /**
     * 9. CANCELAR UMA RESERVA
     *
     * <p>Por que PATCH? Porque é uma alteração PARCIAL do recurso (só o campo
     * status muda) e não há corpo com a representação completa (o que seria PUT).</p>
     *
     * <p>Por que NÃO DELETE? Porque a reserva NÃO é apagada: ela continua existindo
     * com status CANCELADA (fica no histórico e pode ser consultada/filtrada).</p>
     *
     * <p>Responde 200 OK com { id, responsavel, status }.
     * Já cancelada ou concluída -> 409 Conflict. Inexistente -> 404.</p>
     */
    @PatchMapping("/{id}/cancelamento")
    public ResponseEntity<CancelamentoResponseDTO> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.cancelar(id));
    }
}
