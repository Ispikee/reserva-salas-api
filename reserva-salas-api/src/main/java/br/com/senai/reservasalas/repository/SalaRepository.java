package br.com.senai.reservasalas.repository;

import br.com.senai.reservasalas.entity.Sala;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * REPOSITORY da Sala: camada que conversa com o banco.
 *
 * <p>Basta ESTENDER {@code JpaRepository<Entidade, TipoDoId>} e o Spring Data JPA
 * cria a implementação sozinho em tempo de execução. Já vêm prontos:</p>
 * <ul>
 *   <li>{@code save(sala)}      -> INSERT (id null) ou UPDATE (id preenchido)</li>
 *   <li>{@code findAll()}       -> SELECT * FROM salas</li>
 *   <li>{@code findById(id)}    -> SELECT ... WHERE id = ? (retorna Optional)</li>
 *   <li>{@code existsById(id)}, {@code deleteById(id)}, {@code count()}...</li>
 * </ul>
 *
 * <p>Para as salas, o enunciado não pede nenhuma consulta especial,
 * então a interface fica vazia mesmo.</p>
 */
@Repository // opcional em interfaces que estendem JpaRepository, mas deixa a intenção clara
public interface SalaRepository extends JpaRepository<Sala, Long> {
}
