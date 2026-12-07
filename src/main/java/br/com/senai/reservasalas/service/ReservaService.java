package br.com.senai.reservasalas.service;

import br.com.senai.reservasalas.dto.CancelamentoResponseDTO;
import br.com.senai.reservasalas.dto.ReservaListagemDTO;
import br.com.senai.reservasalas.dto.ReservaRequestDTO;
import br.com.senai.reservasalas.dto.ReservaResponseDTO;
import br.com.senai.reservasalas.entity.Reserva;
import br.com.senai.reservasalas.entity.Sala;
import br.com.senai.reservasalas.entity.StatusReserva;
import br.com.senai.reservasalas.exception.ConflitoException;
import br.com.senai.reservasalas.exception.RecursoNaoEncontradoException;
import br.com.senai.reservasalas.exception.RegraNegocioException;
import br.com.senai.reservasalas.repository.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * SERVICE da Reserva: aqui ficam TODAS as regras de negócio das reservas
 * (critério 5 da avaliação, que vale 20 pontos).
 *
 * <p>Regras implementadas:</p>
 * <ol>
 *   <li>a sala deve existir (404) e estar ativa (422);</li>
 *   <li>participantes não podem passar da capacidade da sala (422);</li>
 *   <li>início deve ser anterior ao término (422);</li>
 *   <li>status inicial é sempre AGENDADA;</li>
 *   <li>não pode haver conflito com outra reserva AGENDADA da mesma sala (409);</li>
 *   <li>na atualização, a própria reserva não conta como conflito e o status é preservado;</li>
 *   <li>só reservas AGENDADAS podem ser canceladas (409 para CANCELADA/CONCLUIDA);</li>
 *   <li>reserva inexistente -> 404.</li>
 * </ol>
 */
@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;

    /**
     * Reaproveitamos o SalaService para buscar a sala (e lançar 404).
     * Um service pode usar outro service sem problema.
     */
    private final SalaService salaService;

    public ReservaService(ReservaRepository reservaRepository, SalaService salaService) {
        this.reservaRepository = reservaRepository;
        this.salaService = salaService;
    }

    // =====================================================================
    // 5. CADASTRAR
    // =====================================================================
    @Transactional
    public ReservaResponseDTO cadastrar(ReservaRequestDTO dto) {
        // 1) Busca a sala pelo id informado (lança 404 se não existir)
        Sala sala = salaService.buscarEntidadePorId(dto.salaId());

        // 2) Regras de sala ativa, capacidade e período
        validarRegras(dto, sala);

        // 3) Conflito de horário (consulta no BANCO, considerando só AGENDADAS)
        boolean temConflito = reservaRepository.existeConflito(
                sala.getId(), StatusReserva.AGENDADA, dto.dataHoraInicio(), dto.dataHoraFim());
        if (temConflito) {
            throw new ConflitoException(
                    "Já existe uma reserva agendada para esta sala em horário conflitante.");
        }

        // 4) Monta a entidade. O id NÃO é preenchido: o banco gera.
        Reserva reserva = new Reserva();
        copiarDados(dto, reserva, sala);
        // 5) Status inicial definido AUTOMATICAMENTE (o cliente não escolhe)
        reserva.setStatus(StatusReserva.AGENDADA);

        // 6) Salva e devolve o DTO de resposta
        Reserva salva = reservaRepository.save(reserva);
        return ReservaResponseDTO.fromEntity(salva);
    }

    // =====================================================================
    // 6. LISTAR (com filtros opcionais)
    // =====================================================================
    /**
     * Os dois parâmetros podem vir null (não informados). Conforme a
     * combinação, chamamos o método certo do repository.
     *
     * <p>Se o salaId informado não existir, simplesmente não há reservas com
     * ele, e a resposta é uma lista vazia (como pede o enunciado:
     * "caso não existam reservas correspondentes, retornar coleção vazia").</p>
     */
    @Transactional(readOnly = true)
    public List<ReservaListagemDTO> listar(Long salaId, StatusReserva status) {
        List<Reserva> reservas;

        if (salaId != null && status != null) {
            reservas = reservaRepository.findBySalaIdAndStatusOrderByIdAsc(salaId, status);
        } else if (salaId != null) {
            reservas = reservaRepository.findBySalaIdOrderByIdAsc(salaId);
        } else if (status != null) {
            reservas = reservaRepository.findByStatusOrderByIdAsc(status);
        } else {
            reservas = reservaRepository.findAllByOrderByIdAsc();
        }

        return reservas.stream()
                .map(ReservaListagemDTO::fromEntity)
                .toList();
    }

    // =====================================================================
    // 7. BUSCAR POR ID
    // =====================================================================
    @Transactional(readOnly = true)
    public ReservaResponseDTO buscarPorId(Long id) {
        return ReservaResponseDTO.fromEntity(buscarEntidadePorId(id));
    }

    // =====================================================================
    // 8. ATUALIZAR
    // =====================================================================
    @Transactional
    public ReservaResponseDTO atualizar(Long id, ReservaRequestDTO dto) {
        // 1) A reserva precisa existir (404)
        Reserva reserva = buscarEntidadePorId(id);

        // 2) A NOVA sala informada precisa existir (404) ...
        Sala sala = salaService.buscarEntidadePorId(dto.salaId());

        // 3) ... estar ativa, comportar os participantes, e o período deve ser válido
        validarRegras(dto, sala);

        // 4) Conflito IGNORANDO a própria reserva (r.id <> id).
        //    Ex.: mudar de 14h-16h para 15h-17h na mesma sala não pode dar
        //    conflito com o horário antigo dela mesma.
        boolean temConflito = reservaRepository.existeConflitoIgnorandoReserva(
                sala.getId(), StatusReserva.AGENDADA, dto.dataHoraInicio(), dto.dataHoraFim(), reserva.getId());
        if (temConflito) {
            throw new ConflitoException(
                    "Já existe outra reserva agendada para esta sala em horário conflitante.");
        }

        // 5) Atualiza os dados. O id e o STATUS NÃO são alterados (preservados).
        copiarDados(dto, reserva, sala);

        // 6) save() com id preenchido = UPDATE.
        //    (Dentro de @Transactional, o JPA até salvaria sozinho ao final do
        //    método, por "dirty checking", mas chamar save deixa o código mais claro.)
        Reserva atualizada = reservaRepository.save(reserva);
        return ReservaResponseDTO.fromEntity(atualizada);
    }

    // =====================================================================
    // 9. CANCELAR
    // =====================================================================
    @Transactional
    public CancelamentoResponseDTO cancelar(Long id) {
        // 1) A reserva precisa existir (404)
        Reserva reserva = buscarEntidadePorId(id);

        // 2) Só é possível cancelar uma reserva AGENDADA
        if (reserva.getStatus() == StatusReserva.CANCELADA) {
            throw new ConflitoException("A reserva já está cancelada.");
        }
        if (reserva.getStatus() == StatusReserva.CONCLUIDA) {
            throw new ConflitoException("Uma reserva concluída não pode ser cancelada.");
        }

        // 3) Muda o status e salva (UPDATE)
        reserva.setStatus(StatusReserva.CANCELADA);
        Reserva cancelada = reservaRepository.save(reserva);

        return CancelamentoResponseDTO.fromEntity(cancelada);
    }

    // =====================================================================
    // MÉTODOS AUXILIARES (private: só usados dentro desta classe)
    // =====================================================================

    /** Busca a entidade Reserva ou lança 404. */
    private Reserva buscarEntidadePorId(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada com o id " + id));
    }

    /**
     * Regras comuns ao CADASTRO e à ATUALIZAÇÃO.
     * Colocar num método só evita duplicar código (e esquecer uma regra em um dos lados).
     */
    private void validarRegras(ReservaRequestDTO dto, Sala sala) {
        // Sala precisa estar ativa para receber novas reservas.
        // Boolean.TRUE.equals(...) evita NullPointerException caso ativa seja null.
        if (!Boolean.TRUE.equals(sala.getAtiva())) {
            throw new RegraNegocioException("A sala informada está inativa e não aceita novas reservas.");
        }

        // Quantidade de participantes não pode ULTRAPASSAR a capacidade
        // (igual à capacidade pode: sala de 12 comporta 12 pessoas).
        if (dto.quantidadeParticipantes() > sala.getCapacidade()) {
            throw new RegraNegocioException("A quantidade de participantes (" + dto.quantidadeParticipantes()
                    + ") ultrapassa a capacidade da sala (" + sala.getCapacidade() + ").");
        }

        // Início deve ser ANTERIOR ao término. "!isBefore" também barra início == fim
        // (uma reserva de duração zero não faz sentido).
        if (!dto.dataHoraInicio().isBefore(dto.dataHoraFim())) {
            throw new RegraNegocioException("A data e hora de início devem ser anteriores à data e hora de término.");
        }
    }

    /**
     * Copia os dados do DTO para a entidade. Usado no cadastro e na atualização.
     * Repare que NÃO mexe em id nem em status.
     */
    private void copiarDados(ReservaRequestDTO dto, Reserva reserva, Sala sala) {
        reserva.setResponsavel(dto.responsavel());
        reserva.setEmailResponsavel(dto.emailResponsavel());
        reserva.setQuantidadeParticipantes(dto.quantidadeParticipantes());
        reserva.setDataHoraInicio(dto.dataHoraInicio());
        reserva.setDataHoraFim(dto.dataHoraFim());
        reserva.setFinalidade(dto.finalidade());
        reserva.setSala(sala);
    }
}
