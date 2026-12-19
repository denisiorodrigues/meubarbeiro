CREATE TABLE unidade (
                         id          BIGSERIAL PRIMARY KEY,
                         nome        VARCHAR(150) NOT NULL,
                         logradouro  VARCHAR(200) NOT NULL,
                         numero      VARCHAR(10)  NOT NULL,
                         complemento VARCHAR(100),
                         bairro      VARCHAR(100) NOT NULL,
                         cidade      VARCHAR(100) NOT NULL,
                         uf          VARCHAR(2)   NOT NULL,
                         cep         VARCHAR(8)   NOT NULL,
                         telefone    VARCHAR(20)  NOT NULL,
                         ativa       BOOLEAN      NOT NULL DEFAULT TRUE
);