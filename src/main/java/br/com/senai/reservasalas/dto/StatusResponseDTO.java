package br.com.senai.reservasalas.dto;

/**
 * Resposta da rota pública GET /status:  { "status": "online" }
 * Um record com um único campo "status" gera exatamente esse JSON.
 */
public record StatusResponseDTO(String status) {
}
