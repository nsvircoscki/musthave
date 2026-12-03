DELETE FROM clothes;

ALTER TABLE clothes
    ADD COLUMN external_id VARCHAR(50) NOT NULL,
    ADD COLUMN currency    VARCHAR(3)  NOT NULL,
    ADD COLUMN updated_at  TIMESTAMP   NOT NULL DEFAULT now(),
    ALTER COLUMN name TYPE VARCHAR(255),
    ADD CONSTRAINT uq_clothes_brand_external_id UNIQUE (brand, external_id);
