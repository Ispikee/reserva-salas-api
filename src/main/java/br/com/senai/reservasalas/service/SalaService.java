package br.com.senai.reservasalas.service;

import br.com.senai.reservasalas.dto.SalaRequestDTO;
import br.com.senai.reservasalas.dto.SalaResponseDTO;
import br.com.senai.reservasalas.entity.Sala;
import br.com.senai.reservasalas.exception.RecursoNaoEncontradoException;
import br.com.senai.reservasalas.repository.SalaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * SERVICE da Sala: camada de REGRAS DE NEGÓCIO.
 *
 * <p>Divisão de responsabilidades (o que o professor avalia no critério 1):</p>
 * <pre>
 *  Controller -> recebe a requisição HTTP, valida o formato (@Valid), chama o service
 *                e escolhe o código de status da resposta. NÃO tem regra de negócio.
 *  Service    -> aplica as regras, converte DTO <-> entidade, lança exceções de negócio.
 *  Repository -> só acessa o banco (salvar, buscar, consultar).
 * </pre>
 *
 * <p>{@code @Service} registra a classe como um componente do Spring, para que
 * ela possa ser injetada no controller.</p>
 */
@Service
public class SalaService {

    private final SalaRepository salaRepository;

    /**
     * INJEÇÃO DE DEPENDÊNCIA pelo construtor: o Spring cria o SalaRepository e
     * entrega aqui automaticamente (não precisamos dar "new").
     * Com um único construtor, nem é preciso usar @Autowired.
     * O "final" garante que a dependência não será trocada depois.
     */
    public SalaService(SalaRepository salaRepository) {
        this.salaRepository = salaRepository;
    }

    /**
     * Cadastra uma nova sala.
     * {@code @Transactional}: tudo dentro do método roda em uma transação;
     * se der exceção, nada é gravado (rollback).
     */
    @Transactional
    public SalaResponseDTO cadastrar(SalaRequestDTO dto) {
        // 1) Converte DTO -> entidade (sem id: quem gera é o banco)
        Sala sala = new Sala();
        sala.setNome(dto.nome());
        sala.setLocalizacao(dto.localizacao());
        sala.setCapacidade(dto.capacidade());
        // Se o campo "ativa" não vier no JSON, a sala é criada como ativa.
        sala.setAtiva(dto.ativa() != null ? dto.ativa() : Boolean.TRUE);

        // 2) Salva. O objeto retornado já vem com o id gerado.
        Sala salva = salaRepository.save(sala);

        // 3) Converte entidade -> DTO de resposta
        return SalaResponseDTO.fromEntity(salva);
    }

    /**
     * Lista todas as salas. Se não houver nenhuma, o findAll devolve uma lista
     * VAZIA (nunca null), e a API responde [] com status 200, como pede o enunciado.
     *
     * <p>{@code readOnly = true}: avisa que o método só lê dados (pequena otimização).</p>
     */
    @Transactional(readOnly = true)
    public List<SalaResponseDTO> listar() {
        return salaRepository.findAll()
                .stream()                         // percorre cada Sala...
                .map(SalaResponseDTO::fromEntity) // ...converte em SalaResponseDTO...
                .toList();                        // ...e junta tudo em uma lista
    }

    /** Busca uma sala pelo id e devolve o DTO (404 se não existir). */
    @Transactional(readOnly = true)
    public SalaResponseDTO buscarPorId(Long id) {
        return SalaResponseDTO.fromEntity(buscarEntidadePorId(id));
    }

    /**
     * Busca a ENTIDADE Sala pelo id ou lança 404.
     *
     * <p>É público porque o ReservaService também precisa dele (para validar a
     * sala da reserva). Assim a mensagem/regra de "sala não encontrada" fica em
     * um lugar só, em vez de ser repetida.</p>
     *
     * <p>{@code findById} devolve um {@code Optional<Sala>} (pode ter ou não ter sala).
     * {@code orElseThrow} devolve a sala, ou lança a exceção se estiver vazio.</p>
     */
    @Transactional(readOnly = true)
    public Sala buscarEntidadePorId(Long id) {
        return salaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sala não encontrada com o id " + id));
    }
}
