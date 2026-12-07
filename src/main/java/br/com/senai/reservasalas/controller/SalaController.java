package br.com.senai.reservasalas.controller;

import br.com.senai.reservasalas.dto.SalaRequestDTO;
import br.com.senai.reservasalas.dto.SalaResponseDTO;
import br.com.senai.reservasalas.service.SalaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * CONTROLLER de Salas: a "porta de entrada" HTTP para o recurso /salas.
 *
 * <p>Responsabilidades do controller (e SÓ delas):</p>
 * <ul>
 *   <li>mapear rota + método HTTP;</li>
 *   <li>ler corpo (@RequestBody), parâmetros de rota (@PathVariable) e de consulta (@RequestParam);</li>
 *   <li>disparar a validação do DTO (@Valid);</li>
 *   <li>chamar o service;</li>
 *   <li>escolher o código de status HTTP da resposta.</li>
 * </ul>
 *
 * <p>Todas as rotas daqui exigem autenticação (anyRequest().authenticated() no SecurityConfig).</p>
 *
 * <pre>
 *  POST /salas       -> 201 Created  (cadastrar)
 *  GET  /salas       -> 200 OK       (listar; [] se vazio)
 *  GET  /salas/{id}  -> 200 OK       (buscar; 404 se não existir)
 * </pre>
 */
@RestController
@RequestMapping("/salas")
public class SalaController {

    private final SalaService salaService;

    public SalaController(SalaService salaService) {
        this.salaService = salaService;
    }

    /**
     * 2. CADASTRAR UMA SALA
     *
     * <p>POST porque CRIA um novo recurso (e o id é gerado pelo servidor).</p>
     *
     * <p>Responde <b>201 Created</b> (e não 200), que é o código correto para criação,
     * junto com o cabeçalho {@code Location: http://localhost:8080/salas/1}
     * indicando onde o novo recurso pode ser consultado.</p>
     *
     * <p>{@code @Valid} ativa as validações do SalaRequestDTO. Se algo falhar,
     * o método nem chega a executar: o GlobalExceptionHandler responde 400.</p>
     */
    @PostMapping
    public ResponseEntity<SalaResponseDTO> cadastrar(@Valid @RequestBody SalaRequestDTO dto) {
        SalaResponseDTO salaCriada = salaService.cadastrar(dto);

        // Monta a URI do novo recurso: URL atual (/salas) + "/{id}"
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(salaCriada.id())
                .toUri();

        return ResponseEntity.created(location).body(salaCriada);
    }

    /**
     * 3. LISTAR AS SALAS
     * GET porque só consulta. Sem salas -> 200 com [] (lista vazia não é erro, nem 404).
     */
    @GetMapping
    public ResponseEntity<List<SalaResponseDTO>> listar() {
        return ResponseEntity.ok(salaService.listar());
    }

    /**
     * 4. BUSCAR UMA SALA PELO IDENTIFICADOR
     * {@code @PathVariable} pega o {id} da URL. Ex.: GET /salas/1 -> id = 1.
     * Se não existir, o service lança RecursoNaoEncontradoException -> 404.
     */
    @GetMapping("/{id}")
    public ResponseEntity<SalaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(salaService.buscarPorId(id));
    }
}
