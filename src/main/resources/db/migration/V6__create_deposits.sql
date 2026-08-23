CREATE TABLE deposits (
    id BIGSERIAL PRIMARY KEY,

    account_id BIGINT NOT NULL,

    amount NUMERIC(19,4) NOT NULL,

    currency VARCHAR(3) NOT NULL,

    status VARCHAR(20) NOT NULL,

    reference VARCHAR(100) NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_deposit_reference
        UNIQUE (reference),

    CONSTRAINT fk_deposit_account
        FOREIGN KEY (account_id)
        REFERENCES accounts(id),

    CONSTRAINT chk_deposit_amount
        CHECK (amount > 0)
);