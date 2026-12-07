package br.com.senai.reservasalas.exception;

/**
 * Lançada quando um recurso buscado pelo id não existe
 * (sala não encontrada, reserva não encontrada).
 *
 * <p>Vira HTTP <b>404 Not Found</b> no GlobalExceptionHandler.</p>
 *
 * <p>POR QUE criar exceções próprias? O SERVICE não deve saber nada de HTTP
 * (ele só diz "isso não existe"). Quem traduz o erro para um código HTTP é o
 * GlobalExceptionHandler. Isso mantém as camadas separadas.</p>
 *
 * <p>Estende RuntimeException (exceção "não checada"), então não é preciso
 * declarar {@code throws} nos métodos.</p>
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
