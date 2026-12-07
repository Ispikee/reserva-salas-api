package br.com.senai.reservasalas.dto;

import br.com.senai.reservasalas.entity.Reserva;
import br.com.senai.reservasalas.entity.StatusReserva;

import java.time.LocalDateTime;

/**
 * DTO de SAÍDA usado em cada item da LISTAGEM (GET /reservas).
 * Igual ao {@link ReservaResponseDTO}, mas a sala vem só com id e nome,
 * exatamente como no exemplo de resposta do enunciado.
 */
public record ReservaListagemDTO(
        Long id,
        String responsavel,
        String emailResponsavel,
        Integer quantidadeParticipantes,
        LocalDateTime dataHoraInicio,
        LocalDateTime dataHoraFim,
        String finalidade,
        StatusReserva status,
        SalaReferenciaDTO sala
) {
    public static ReservaListagemDTO fromEntity(Reserva reserva) {
        return new ReservaListagemDTO(
                reserva.getId(),
                reserva.getResponsavel(),
                reserva.getEmailResponsavel(),
                reserva.getQuantidadeParticipantes(),
                reserva.getDataHoraInicio(),
                reserva.getDataHoraFim(),
                reserva.getFinalidade(),
                reserva.getStatus(),
                SalaReferenciaDTO.fromEntity(reserva.getSala())
        );
    }
}
