package br.com.senai.reservasalas.entity;

/**
 * Estados possíveis de uma reserva.
 *
 * <p>POR QUE UM ENUM e não uma String livre? Porque o enum limita os valores
 * aos três permitidos pelo enunciado. Se alguém enviar {@code ?status=XYZ},
 * o Spring nem consegue converter e a API responde 400 (tratado no
 * GlobalExceptionHandler). Com String, "agendada", "Agendado" e "AGENDADA"
 * seriam aceitos e virariam bagunça no banco.</p>
 *
 * <p>Fluxo de estados (regras no ReservaService):</p>
 * <pre>
 *   AGENDADA  --(cancelar)-->  CANCELADA
 *   AGENDADA  -------------->  CONCLUIDA   (não há rota para isso no enunciado)
 *   CANCELADA / CONCLUIDA  --(cancelar)-->  ERRO 409
 * </pre>
 */
public enum StatusReserva {
    AGENDADA,
    CANCELADA,
    CONCLUIDA
}
