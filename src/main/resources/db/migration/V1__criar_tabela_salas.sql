-- =====================================================================
-- V1 - Estrutura inicial da aplicação: tabela de SALAS
-- =====================================================================
-- REGRA DE NOME DO FLYWAY:  V<versão>__<descricao>.sql
--   - "V" maiúsculo
--   - número da versão (1, 2, 3...)
--   - DOIS underlines (__)
--   - descrição com underlines no lugar dos espaços
--
-- NUNCA altere uma migration que já foi executada: o Flyway guarda um
-- checksum de cada arquivo na tabela "flyway_schema_history" e dá erro
-- se o conteúdo mudar. Para mudar o banco, crie uma NOVA versão (V3...).
-- (Durante o estudo, se precisar recomeçar, apague e recrie o banco.)
-- =====================================================================

CREATE TABLE salas (
    -- BIGSERIAL = BIGINT com auto incremento. Combina com
    -- @GeneratedValue(strategy = GenerationType.IDENTITY) e "Long id" na entidade.
    id          BIGSERIAL    PRIMARY KEY,

    nome        VARCHAR(100) NOT NULL,
    localizacao VARCHAR(150) NOT NULL,

    -- A regra "capacidade maior que zero" também fica protegida no banco.
    capacidade  INTEGER      NOT NULL,

    -- true = ativa (aceita novas reservas) / false = inativa
    ativa       BOOLEAN      NOT NULL DEFAULT TRUE,

    CONSTRAINT ck_salas_capacidade_positiva CHECK (capacidade > 0)
);
