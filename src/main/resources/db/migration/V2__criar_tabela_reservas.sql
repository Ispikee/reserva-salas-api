-- =====================================================================
-- V2 - Evolução do banco: tabela de RESERVAS e associação com SALAS
-- =====================================================================
-- Relacionamento: 1 sala  --->  N reservas   (um-para-muitos)
--   - cada reserva pertence a UMA única sala (sala_id NOT NULL)
--   - uma sala pode ter VÁRIAS reservas
-- Em banco relacional, o lado "muitos" (reservas) é quem guarda a
-- chave estrangeira (sala_id) apontando para o lado "um" (salas).
-- =====================================================================

CREATE TABLE reservas (
    id                       BIGSERIAL    PRIMARY KEY,
    responsavel              VARCHAR(150) NOT NULL,
    email_responsavel        VARCHAR(150) NOT NULL,
    quantidade_participantes INTEGER      NOT NULL,

    -- TIMESTAMP (sem fuso) combina com LocalDateTime do Java
    data_hora_inicio         TIMESTAMP    NOT NULL,
    data_hora_fim            TIMESTAMP    NOT NULL,

    finalidade               VARCHAR(255) NOT NULL,

    -- O enum StatusReserva é salvo como TEXTO (@Enumerated(EnumType.STRING)).
    -- Guardar como texto é mais seguro que guardar a posição (0,1,2),
    -- porque reordenar o enum no Java não estraga os dados antigos.
    status                   VARCHAR(20)  NOT NULL,

    -- Chave estrangeira para a sala
    sala_id                  BIGINT       NOT NULL,

    CONSTRAINT fk_reservas_sala
        FOREIGN KEY (sala_id) REFERENCES salas (id),

    -- Restrições que repetem no banco as regras validadas na API
    -- (defesa extra: mesmo que alguém insira direto no banco).
    CONSTRAINT ck_reservas_participantes_positivo
        CHECK (quantidade_participantes > 0),
    CONSTRAINT ck_reservas_periodo_valido
        CHECK (data_hora_inicio < data_hora_fim),
    CONSTRAINT ck_reservas_status
        CHECK (status IN ('AGENDADA', 'CANCELADA', 'CONCLUIDA'))
);

-- Índice para deixar rápida a consulta de conflito de horário e os
-- filtros, que sempre buscam por sala e status.
CREATE INDEX idx_reservas_sala_status ON reservas (sala_id, status);
