package br.com.senai.reservasalas.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato padrão (simples) das respostas de ERRO da API. Exemplo:
 *
 * <pre>
 * {
 *   "timestamp": "2026-12-07T10:15:30",
 *   "status": 404,
 *   "erro": "Not Found",
 *   "mensagem": "Sala não encontrada com o id 99",
 *   "path": "/salas/99"
 * }
 * </pre>
 *
 * <p>Em erros de validação vem também "campos", com a mensagem de cada campo inválido:
 * {@code "campos": { "nome": "O nome da sala é obrigatório" } }.</p>
 *
 * <p>{@code @JsonInclude(NON_NULL)} faz com que "campos" só apareça no JSON
 * quando não for null.</p>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResponseDTO(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String path,
        Map<String, String> campos
) {
}
