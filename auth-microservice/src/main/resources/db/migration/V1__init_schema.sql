CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token VARCHAR(255),
    CONSTRAINT fk_tokens_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

INSERT INTO users (login, password)
VALUES
    ('admin', '$2a$12$lVZO5at4Btda/qPive2XqOvY5yI0/rvbHes62WsiYl7rPDSxqU012'),  -- пароль: admin
    ('user',  '$2a$12$xw/Ndp.fq7x0CdBBSo77JucCLlWvLXzCw5.0FNa0yurrqepQAvVB.');   -- пароль: user