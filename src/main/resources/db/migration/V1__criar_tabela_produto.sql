CREATE TABLE produto (
                         id             BIGSERIAL PRIMARY KEY,
                         nome           VARCHAR(50)    NOT NULL,
                         descricao      VARCHAR(100),
                         preco          NUMERIC(10, 2) NOT NULL,
                         quantidade     INTEGER        NOT NULL,
                         categoria      VARCHAR(50)    NOT NULL,
                         data_cadastro  TIMESTAMP
);