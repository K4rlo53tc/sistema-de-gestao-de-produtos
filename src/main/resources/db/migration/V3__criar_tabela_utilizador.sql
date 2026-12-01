CREATE TABLE utilizador
(
    id       BIGSERIAL PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    papel    VARCHAR(20)  NOT NULL
);