CREATE TABLE IF NOT EXISTS generos (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS usuarios (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome      VARCHAR(100) NOT NULL,
    email     VARCHAR(100) NOT NULL UNIQUE,
    senha_hash VARCHAR(100),
    criado_em DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS jogos (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo         VARCHAR(150) NOT NULL,
    desenvolvedora VARCHAR(100) NOT NULL,
    ano_lancamento INT NOT NULL,
    plataforma     VARCHAR(50) NOT NULL,
    descricao      TEXT,
    criado_em      DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_jogo_titulo_plataforma (titulo, plataforma)
);

CREATE TABLE IF NOT EXISTS jogo_genero (
    jogo_id   BIGINT NOT NULL,
    genero_id BIGINT NOT NULL,
    PRIMARY KEY (jogo_id, genero_id),
    FOREIGN KEY (jogo_id)   REFERENCES jogos(id)   ON DELETE CASCADE,
    FOREIGN KEY (genero_id) REFERENCES generos(id)
);

CREATE TABLE IF NOT EXISTS biblioteca (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id    BIGINT NOT NULL,
    jogo_id       BIGINT NOT NULL,
    status        ENUM('QUERO_JOGAR','JOGANDO','ZERADO','ABANDONADO') NOT NULL DEFAULT 'QUERO_JOGAR',
    horas_jogadas DECIMAL(8,1) NOT NULL DEFAULT 0,
    adicionado_em DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_biblioteca_usuario_jogo (usuario_id, jogo_id),
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY (jogo_id)    REFERENCES jogos(id)    ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS avaliacoes (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    jogo_id    BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    nota       INT NOT NULL,
    comentario TEXT,
    criado_em  DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_avaliacao_usuario_jogo (usuario_id, jogo_id),
    CONSTRAINT ck_nota CHECK (nota BETWEEN 1 AND 10),
    FOREIGN KEY (jogo_id)    REFERENCES jogos(id)    ON DELETE CASCADE,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
);
