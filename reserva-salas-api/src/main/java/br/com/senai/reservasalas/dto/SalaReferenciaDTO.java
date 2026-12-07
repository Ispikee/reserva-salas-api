package br.com.senai.reservasalas.dto;

import br.com.senai.reservasalas.entity.Sala;

/**
 * Referência mínima da sala usada na LISTAGEM de reservas (GET /reservas).
 * O enunciado mostra, na listagem, apenas:
 *
 * <pre>
 * "sala": { "id": 1, "nome": "Sala de Reuniões 1" }
 * </pre>
 *
 * <p>Por isso existe um DTO separado do {@link SalaResumoDTO} (que tem localização).
 * Se na prova faltar tempo, usar o SalaResumoDTO na listagem também funciona —
 * só devolveria um campo a mais.</p>
 */
public record SalaReferenciaDTO(
        Long id,
        String nome
) {
    public static SalaReferenciaDTO fromEntity(Sala sala) {
        return new SalaReferenciaDTO(sala.getId(), sala.getNome());
    }
}
