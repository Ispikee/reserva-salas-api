package br.com.senai.reservasalas.dto;

import br.com.senai.reservasalas.entity.Reserva;
import br.com.senai.reservasalas.entity.StatusReserva;

import java.time.LocalDateTime;

/**
 * DTO de SAÍDA "completo" da reserva. Usado nas respostas de:
 * <ul>
 *   <li>POST /reservas</li>
 *   <li>GET  /reservas/{id}</li>
 *   <li>PUT  /reservas/{id}</li>
 * </ul>
 * A sala vem resumida (id, nome, localizacao) através do {@link SalaResumoDTO}.
 */
public record ReservaResponseDTO(
        Long id,
        String responsavel,
        String emailResponsavel,
        Integer quantidadeParticipantes,
        LocalDateTime dataHoraInicio,
        LocalDateTime dataHoraFim,
        String finalidade,
        StatusReserva status,   // o Jackson escreve o enum como texto: "AGENDADA"
        SalaResumoDTO sala
) {

    /**
     * Converte entidade -> DTO.
     * ATENÇÃO: reserva.getSala() é LAZY, então este método precisa ser chamado
     * DENTRO de um método @Transactional do service (com a sessão do banco aberta).
     */
    public static ReservaResponseDTO fromEntity(Reserva reserva) {
        return new ReservaResponseDTO(
                reserva.getId(),
                reserva.getResponsavel(),
                reserva.getEmailResponsavel(),
                reserva.getQuantidadeParticipantes(),
                reserva.getDataHoraInicio(),
                reserva.getDataHoraFim(),
                reserva.getFinalidade(),
                reserva.getStatus(),
                SalaResumoDTO.fromEntity(reserva.getSala())
        );
    }
}
