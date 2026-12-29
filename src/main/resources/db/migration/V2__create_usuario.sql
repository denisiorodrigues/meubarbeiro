CREATE TABLE usuario (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(150) NOT NULL,
    email       VARCHAR(150) NOT NULL,
    telefone    VARCHAR(20) NOT NULL,
    papel       VARCHAR(20) NOT NULL,
    unidade_id  BIGINT REFERENCES unidade(id),
    ativo       BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_usuario_gerente_unidade CHECK ((papel <> 'GERENTE_UNIDADE') OR (unidade_id is not null))
);

CREATE UNIQUE INDEX uk_usuario_email ON usuario (lower(email));
