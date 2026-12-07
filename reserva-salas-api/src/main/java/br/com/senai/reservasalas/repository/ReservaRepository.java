package br.com.senai.reservasalas.repository;

import br.com.senai.reservasalas.entity.Reserva;
import br.com.senai.reservasalas.entity.StatusReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REPOSITORY da Reserva.
 *
 * <p>Aqui aparecem os dois tipos de consulta do Spring Data JPA:</p>
 * <ol>
 *   <li><b>Query methods (consulta pelo nome do método)</b>: o Spring LÊ o nome
 *       do método e monta o SQL. Ex.: {@code findBySalaIdAndStatus} vira
 *       {@code WHERE sala_id = ? AND status = ?}.
 *       "SalaId" navega no relacionamento: atributo {@code sala} -> atributo {@code id}.</li>
 *   <li><b>@Query com JPQL</b>: escrevemos a consulta "na mão", usando os nomes
 *       das CLASSES e ATRIBUTOS Java (Reserva, r.sala.id), não das tabelas.</li>
 * </ol>
 */
@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // =====================================================================
    // FILTROS DA LISTAGEM (GET /reservas?salaId=..&status=..)
    // ---------------------------------------------------------------------
    // Um método para cada combinação de filtros. O ReservaService decide
    // qual chamar conforme os parâmetros recebidos. "OrderByIdAsc" garante
    // que a lista sempre venha na mesma ordem (por id crescente).
    // =====================================================================

    /** Sem filtros: todas as reservas. */
    List<Reserva> findAllByOrderByIdAsc();

    /** Só filtro de sala:   WHERE sala_id = ? */
    List<Reserva> findBySalaIdOrderByIdAsc(Long salaId);

    /** Só filtro de status: WHERE status = ? */
    List<Reserva> findByStatusOrderByIdAsc(StatusReserva status);

    /** Os dois filtros:     WHERE sala_id = ? AND status = ? */
    List<Reserva> findBySalaIdAndStatusOrderByIdAsc(Long salaId, StatusReserva status);

    // =====================================================================
    // CONSULTA DE CONFLITO DE HORÁRIO (feita no BANCO, como pede o enunciado)
    // ---------------------------------------------------------------------
    // Dois períodos [inicioA, fimA) e [inicioB, fimB) se cruzam quando:
    //
    //        inicioExistente < fimNovo   E   fimExistente > inicioNovo
    //
    // Conferindo com o exemplo do enunciado (existente 14:00 até 16:00):
    //   13:00-15:00 -> 14<15 e 16>13 -> CONFLITO
    //   14:30-15:30 -> 14<15:30 e 16>14:30 -> CONFLITO
    //   15:00-17:00 -> 14<17 e 16>15 -> CONFLITO
    //   14:00-16:00 -> 14<16 e 16>14 -> CONFLITO
    //   12:00-14:00 -> 14<14? NÃO -> sem conflito (termina quando a outra começa)
    //   16:00-18:00 -> 16>16? NÃO -> sem conflito (começa quando a outra termina)
    //
    // Usamos "<" e ">" (estritos), e não "<=" e ">=", justamente para que
    // horários "encostados" (fim de uma = início da outra) sejam permitidos.
    //
    // Só contam reservas da MESMA sala e com status AGENDADA
    // (CANCELADA e CONCLUIDA não bloqueiam o horário).
    //
    // "SELECT COUNT(r) > 0" devolve true/false direto.
    // =====================================================================

    /**
     * Usado no CADASTRO: existe alguma reserva AGENDADA na sala que cruze o período?
     */
    @Query("""
            SELECT COUNT(r) > 0
              FROM Reserva r
             WHERE r.sala.id = :salaId
               AND r.status = :status
               AND r.dataHoraInicio < :fim
               AND r.dataHoraFim > :inicio
            """)
    boolean existeConflito(@Param("salaId") Long salaId,
                           @Param("status") StatusReserva status,
                           @Param("inicio") LocalDateTime inicio,
                           @Param("fim") LocalDateTime fim);

    /**
     * Usado na ATUALIZAÇÃO: igual à consulta acima, mas IGNORANDO a própria
     * reserva que está sendo editada ({@code r.id <> :reservaId}).
     *
     * <p>Sem isso, ao mudar uma reserva de 14h-16h para 15h-17h na mesma sala,
     * ela entraria em conflito com ela mesma (14h-16h ainda está salvo no banco).</p>
     */
    @Query("""
            SELECT COUNT(r) > 0
              FROM Reserva r
             WHERE r.sala.id = :salaId
               AND r.status = :status
               AND r.dataHoraInicio < :fim
               AND r.dataHoraFim > :inicio
               AND r.id <> :reservaId
            """)
    boolean existeConflitoIgnorandoReserva(@Param("salaId") Long salaId,
                                           @Param("status") StatusReserva status,
                                           @Param("inicio") LocalDateTime inicio,
                                           @Param("fim") LocalDateTime fim,
                                           @Param("reservaId") Long reservaId);
}
