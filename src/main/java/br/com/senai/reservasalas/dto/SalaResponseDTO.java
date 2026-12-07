package br.com.senai.reservasalas.dto;

import br.com.senai.reservasalas.entity.Sala;

/**
 * DTO de SAÍDA da sala (resposta de POST /salas, GET /salas e GET /salas/{id}).
 *
 * <p>Tem exatamente os campos do JSON do enunciado: id, nome, localizacao,
 * capacidade, ativa. Repare que a lista de reservas da entidade NÃO aparece
 * aqui — a resposta não expõe a estrutura de persistência.</p>
 */
public record SalaResponseDTO(
        Long id,
        String nome,
        String localizacao,
        Integer capacidade,
        Boolean ativa
) {

    /**
     * "Método fábrica" que converte a entidade em DTO.
     * Deixar a conversão aqui evita repetir o mesmo código em vários lugares.
     * Uso: {@code SalaResponseDTO.fromEntity(sala)}
     */
    public static SalaResponseDTO fromEntity(Sala sala) {
        return new SalaResponseDTO(
                sala.getId(),
                sala.getNome(),
                sala.getLocalizacao(),
                sala.getCapacidade(),
                sala.getAtiva()
        );
    }
}
