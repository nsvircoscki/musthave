-- Primeira versão do banco do MustHave.
-- Regra do Flyway: NUNCA edite uma migration que já rodou; crie V2__..., V3__... para mudanças.

CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    birth_date    DATE         NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    photo_url     TEXT,
    created_at    TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE TABLE clothes (
    id          BIGSERIAL PRIMARY KEY,
    category    VARCHAR(10)    NOT NULL CHECK (category IN ('HAT', 'TOP', 'PANTS', 'SHOES')),
    name        VARCHAR(120)   NOT NULL,
    brand       VARCHAR(80)    NOT NULL,
    price       NUMERIC(10, 2) NOT NULL,
    image_url   TEXT           NOT NULL, -- imagem do produto (da marca)
    product_url TEXT           NOT NULL  -- link da loja para comprar
);

CREATE INDEX idx_clothes_category ON clothes (category);

CREATE TABLE saved_items (
    user_id     BIGINT    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    clothing_id BIGINT    NOT NULL REFERENCES clothes (id) ON DELETE CASCADE,
    saved_at    TIMESTAMP NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, clothing_id)
);
