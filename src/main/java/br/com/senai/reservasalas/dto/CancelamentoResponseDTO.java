package br.com.senai.reservasalas.dto;

import br.com.senai.reservasalas.entity.Reserva;
import br.com.senai.reservasalas.entity.StatusReserva;

/**
 * DTO de SAÍDA do cancelamento (PATCH /reservas/{id}/cancelamento).
 * O enunciado pede uma resposta enxuta:
 *
 * <pre>
 * { "id": 1, "responsavel": "Maria da Silva", "status": "CANCELADA" }
 * </pre>
 */
public record CancelamentoResponseDTO(
        Long id,
        String responsavel,
        StatusReserva status
) {
    public static CancelamentoResponseDTO fromEntity(Reserva reserva) {
        return new CancelamentoResponseDTO(reserva.getId(), reserva.getResponsavel(), reserva.getStatus());
    }
}
