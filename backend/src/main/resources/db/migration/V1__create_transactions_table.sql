CREATE TABLE IF NOT EXISTS transactions (
    id            BIGSERIAL PRIMARY KEY,
    type          INTEGER      NOT NULL,
    description   VARCHAR(50)  NOT NULL,
    nature        VARCHAR(10)  NOT NULL,
    sign          CHAR(1)      NOT NULL,
    occurrence_date DATE        NOT NULL,
    occurrence_time TIME        NOT NULL,
    amount        DECIMAL(15,2) NOT NULL,
    cpf           VARCHAR(11)  NOT NULL,
    card          VARCHAR(12)  NOT NULL,
    store_owner   VARCHAR(14)  NOT NULL,
    store_name    VARCHAR(19)  NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_transactions_store_name ON transactions (store_name);
CREATE INDEX idx_transactions_occurrence_date ON transactions (occurrence_date);
