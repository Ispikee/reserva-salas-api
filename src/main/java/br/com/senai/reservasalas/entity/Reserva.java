package br.com.senai.reservasalas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * ENTIDADE Reserva: representa uma linha da tabela {@code reservas} (migration V2).
 *
 * <p>Atenção aos nomes: no Java usamos camelCase ({@code emailResponsavel}) e no
 * banco snake_case ({@code email_responsavel}). O Spring Boot já converte um no
 * outro automaticamente; o {@code @Column(name = ...)} abaixo só deixa isso
 * explícito para facilitar a leitura.</p>
 */
@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "responsavel", nullable = false, length = 150)
    private String responsavel;

    @Column(name = "email_responsavel", nullable = false, length = 150)
    private String emailResponsavel;

    @Column(name = "quantidade_participantes", nullable = false)
    private Integer quantidadeParticipantes;

    /**
     * LocalDateTime = data + hora, sem fuso horário. É o tipo que combina com o
     * formato do enunciado ("2026-12-10T14:00:00") e com TIMESTAMP no banco.
     */
    @Column(name = "data_hora_inicio", nullable = false)
    private LocalDateTime dataHoraInicio;

    @Column(name = "data_hora_fim", nullable = false)
    private LocalDateTime dataHoraFim;

    @Column(name = "finalidade", nullable = false, length = 255)
    private String finalidade;

    /**
     * {@code EnumType.STRING} grava o NOME do enum ("AGENDADA") no banco.
     * NUNCA use o padrão (ORDINAL), que grava 0, 1, 2 — se a ordem do enum mudar,
     * os dados antigos passam a significar outra coisa.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusReserva status;

    /**
     * Lado "muitos" do relacionamento: MUITAS reservas -> UMA sala.
     *
     * <ul>
     *   <li>{@code @ManyToOne}: cada reserva aponta para uma única sala.</li>
     *   <li>{@code @JoinColumn(name = "sala_id")}: nome da coluna de chave
     *       estrangeira criada na migration V2. Este lado é o DONO do relacionamento.</li>
     *   <li>{@code optional = false} / {@code nullable = false}: toda reserva tem sala.</li>
     *   <li>{@code FetchType.LAZY}: só busca a sala no banco quando for usada
     *       (o padrão do @ManyToOne é EAGER, que faz consultas desnecessárias).</li>
     * </ul>
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sala_id", nullable = false)
    private Sala sala;

    public Reserva() {
    }

    // ------------------------------------------------------------------
    // Getters e setters
    // ------------------------------------------------------------------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(String responsavel) {
        this.responsavel = responsavel;
    }

    public String getEmailResponsavel() {
        return emailResponsavel;
    }

    public void setEmailResponsavel(String emailResponsavel) {
        this.emailResponsavel = emailResponsavel;
    }

    public Integer getQuantidadeParticipantes() {
        return quantidadeParticipantes;
    }

    public void setQuantidadeParticipantes(Integer quantidadeParticipantes) {
        this.quantidadeParticipantes = quantidadeParticipantes;
    }

    public LocalDateTime getDataHoraInicio() {
        return dataHoraInicio;
    }

    public void setDataHoraInicio(LocalDateTime dataHoraInicio) {
        this.dataHoraInicio = dataHoraInicio;
    }

    public LocalDateTime getDataHoraFim() {
        return dataHoraFim;
    }

    public void setDataHoraFim(LocalDateTime dataHoraFim) {
        this.dataHoraFim = dataHoraFim;
    }

    public String getFinalidade() {
        return finalidade;
    }

    public void setFinalidade(String finalidade) {
        this.finalidade = finalidade;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public void setStatus(StatusReserva status) {
        this.status = status;
    }

    public Sala getSala() {
        return sala;
    }

    public void setSala(Sala sala) {
        this.sala = sala;
    }
}
