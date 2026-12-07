package br.com.senai.reservasalas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * ENTIDADE Sala: representa uma linha da tabela {@code salas} no banco.
 *
 * <p>Entidade x DTO: a entidade é o "espelho" da tabela e só deve ser usada
 * entre service e repository. Ela NUNCA é devolvida direto pelo controller —
 * para isso existem os DTOs (pasta dto). Assim a API não expõe detalhes da
 * persistência (como a lista de reservas abaixo) e evita loops infinitos no JSON
 * (sala -> reservas -> sala -> reservas...).</p>
 *
 * <p>Não usei Lombok para o código compilar em qualquer máquina sem plugin.
 * Se você usa Lombok nas aulas, pode trocar getters/setters por
 * {@code @Getter @Setter @NoArgsConstructor}.</p>
 */
@Entity                 // diz ao JPA que esta classe é mapeada para uma tabela
@Table(name = "salas")  // nome da tabela criada na migration V1
public class Sala {

    /**
     * Identificador gerado pelo banco.
     * IDENTITY = usa a coluna BIGSERIAL (auto incremento) do PostgreSQL.
     * Tipo Long (objeto) porque, antes de salvar, o id ainda é null.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 150)
    private String localizacao;

    /** Capacidade máxima de pessoas. Integer porque é um número inteiro. */
    @Column(nullable = false)
    private Integer capacidade;

    /** true = ativa para novas reservas; false = inativa. Boolean (sim/não). */
    @Column(nullable = false)
    private Boolean ativa;

    /**
     * Lado "um" do relacionamento 1:N (uma sala -> várias reservas).
     *
     * <p>{@code mappedBy = "sala"} indica que quem é DONO do relacionamento
     * (quem tem a chave estrangeira sala_id) é o atributo {@code sala} da
     * classe Reserva. Esta lista NÃO cria coluna nenhuma na tabela salas.</p>
     *
     * <p>Esse lado é opcional (a API funcionaria só com o @ManyToOne em Reserva),
     * mas deixa explícito no modelo que "uma sala pode possuir várias reservas".
     * O padrão do @OneToMany é LAZY: as reservas só são buscadas se alguém
     * chamar getReservas(), então não pesa nas consultas de salas.</p>
     */
    @OneToMany(mappedBy = "sala")
    private List<Reserva> reservas = new ArrayList<>();

    /** Construtor vazio: OBRIGATÓRIO para o JPA conseguir criar o objeto. */
    public Sala() {
    }

    // ------------------------------------------------------------------
    // Getters e setters (o JPA e o service usam para ler/escrever campos)
    // ------------------------------------------------------------------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao;
    }

    public Integer getCapacidade() {
        return capacidade;
    }

    public void setCapacidade(Integer capacidade) {
        this.capacidade = capacidade;
    }

    public Boolean getAtiva() {
        return ativa;
    }

    public void setAtiva(Boolean ativa) {
        this.ativa = ativa;
    }

    public List<Reserva> getReservas() {
        return reservas;
    }
}
