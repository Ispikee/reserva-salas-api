package br.com.senai.reservasalas.controller;

import br.com.senai.reservasalas.dto.StatusResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 1. VERIFICAR O FUNCIONAMENTO DA APLICAÇÃO
 *
 * <p>GET /status  -> 200 OK  { "status": "online" }</p>
 *
 * <p>Rota PÚBLICA: liberada no SecurityConfig com permitAll().
 * GET porque é apenas uma consulta, sem alterar nada no servidor.</p>
 */
@RestController            // controller REST: o retorno dos métodos vira JSON
@RequestMapping("/status") // prefixo da rota
public class StatusController {

    @GetMapping
    public ResponseEntity<StatusResponseDTO> verificarStatus() {
        return ResponseEntity.ok(new StatusResponseDTO("online"));
    }
}
