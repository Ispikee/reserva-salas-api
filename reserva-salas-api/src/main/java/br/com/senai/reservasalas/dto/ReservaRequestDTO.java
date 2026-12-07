package br.com.senai.reservasalas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

/**
 * DTO de ENTRADA da reserva. Usado em DOIS lugares:
 * <ul>
 *   <li>POST /reservas      (cadastrar)</li>
 *   <li>PUT  /reservas/{id} (atualizar) — o corpo do enunciado é o mesmo.</li>
 * </ul>
 *
 * <p>Repare que:</p>
 * <ul>
 *   <li>NÃO existe campo "id": ele é gerado pelo banco (POST) ou vem da URL (PUT);</li>
 *   <li>NÃO existe campo "status": no cadastro é sempre AGENDADA e na atualização
 *       o status atual é preservado. Se o cliente mandar "status" no JSON, o campo
 *       é simplesmente ignorado;</li>
 *   <li>a sala chega só pelo identificador ({@code salaId}), como pede o enunciado.
 *       O service usa esse id para buscar a sala no banco.</li>
 * </ul>
 *
 * <p>A regra "início anterior ao término" envolve DOIS campos ao mesmo tempo,
 * então ela é verificada no ReservaService (regra de negócio), que responde 422.</p>
 */
public record ReservaRequestDTO(

        @NotBlank(message = "O nome do responsável é obrigatório")
        String responsavel,

        // @NotBlank garante que veio preenchido; @Email garante o formato (algo@dominio)
        @NotBlank(message = "O e-mail do responsável é obrigatório")
        @Email(message = "O e-mail do responsável deve estar em um formato válido")
        String emailResponsavel,

        @NotNull(message = "A quantidade de participantes é obrigatória")
        @Positive(message = "A quantidade de participantes deve ser maior que zero")
        Integer quantidadeParticipantes,

        // O Jackson converte automaticamente "2026-12-10T14:00:00" (padrão ISO) em LocalDateTime.
        // Se vier num formato errado, ex. "10/12/2026", gera HttpMessageNotReadableException -> 400.
        @NotNull(message = "A data e hora de início são obrigatórias")
        LocalDateTime dataHoraInicio,

        @NotNull(message = "A data e hora de término são obrigatórias")
        LocalDateTime dataHoraFim,

        @NotBlank(message = "A finalidade da reserva é obrigatória")
        String finalidade,

        @NotNull(message = "A sala é obrigatória (informe o salaId)")
        Long salaId
) {
}
