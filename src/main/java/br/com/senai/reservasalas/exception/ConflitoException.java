package br.com.senai.reservasalas.exception;

/**
 * Lançada quando a operação entra em conflito com o ESTADO ATUAL do recurso:
 * <ul>
 *   <li>conflito de horário com outra reserva AGENDADA da mesma sala;</li>
 *   <li>tentativa de cancelar uma reserva já CANCELADA;</li>
 *   <li>tentativa de cancelar uma reserva CONCLUIDA.</li>
 * </ul>
 *
 * <p>Vira HTTP <b>409 Conflict</b>, que significa justamente "a requisição
 * conflita com o estado atual do recurso no servidor".</p>
 */
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
