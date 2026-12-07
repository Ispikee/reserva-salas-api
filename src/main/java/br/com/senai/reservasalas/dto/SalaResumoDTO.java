package br.com.senai.reservasalas.dto;

import br.com.senai.reservasalas.entity.Sala;

/**
 * Resumo da sala que aparece DENTRO da reserva nas respostas de
 * cadastro (POST), busca por id (GET /reservas/{id}) e atualização (PUT):
 *
 * <pre>
 * "sala": { "id": 1, "nome": "Sala de Reuniões 1", "localizacao": "Bloco A - Segundo andar" }
 * </pre>
 *
 * <p>POR QUE NÃO usar a entidade Sala aqui? Porque ela tem a lista de reservas,
 * que tem a sala, que tem a lista de reservas... (loop infinito no JSON) e
 * exporia campos que o enunciado não pede.</p>
 */
public record SalaResumoDTO(
        Long id,
        String nome,
        String localizacao
) {
    public static SalaResumoDTO fromEntity(Sala sala) {
        return new SalaResumoDTO(sala.getId(), sala.getNome(), sala.getLocalizacao());
    }
}
