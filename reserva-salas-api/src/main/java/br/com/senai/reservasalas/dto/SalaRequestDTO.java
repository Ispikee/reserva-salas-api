package br.com.senai.reservasalas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * DTO de ENTRADA para cadastrar uma sala (corpo do POST /salas).
 *
 * <p>POR QUE DTO? O cliente não deve mandar o "id" (gerado pelo banco) nem
 * ter acesso a campos internos da entidade. O DTO define exatamente o que a
 * API aceita.</p>
 *
 * <p>POR QUE {@code record}? Disponível desde o Java 16, o record cria sozinho
 * construtor, getters ({@code nome()}, {@code capacidade()}...), equals,
 * hashCode e toString. É perfeito para DTO, que só carrega dados.
 * O Jackson (biblioteca de JSON do Spring) já sabe converter JSON em record.</p>
 *
 * <p>As anotações de validação só são verificadas porque o controller usa
 * {@code @Valid @RequestBody}. Se falharem, o Spring lança
 * MethodArgumentNotValidException, que o GlobalExceptionHandler transforma em 400.</p>
 */
public record SalaRequestDTO(

        // @NotBlank: não pode ser null, nem "" nem "   " (só para String)
        @NotBlank(message = "O nome da sala é obrigatório")
        String nome,

        @NotBlank(message = "A localização da sala é obrigatória")
        String localizacao,

        // Integer (e não int) para conseguir detectar quando o campo NÃO foi enviado (null).
        // @NotNull: campo obrigatório | @Positive: maior que zero (1, 2, 3...)
        @NotNull(message = "A capacidade da sala é obrigatória")
        @Positive(message = "A capacidade deve ser maior que zero")
        Integer capacidade,

        // Boolean (objeto) pelo mesmo motivo. Se não for enviado, o service
        // assume "true" (sala ativa), que é o comportamento mais natural.
        Boolean ativa
) {
}
