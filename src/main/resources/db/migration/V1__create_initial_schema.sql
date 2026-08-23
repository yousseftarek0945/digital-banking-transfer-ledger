CREATE TABLE customers (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_customer_status
        CHECK (status IN ('ACTIVE', 'SUSPENDED', 'BLOCKED'))
);


CREATE TABLE system_users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_system_user_role
        CHECK (role IN ('CUSTOMER', 'APPROVER'))
);


CREATE TABLE accounts (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_number VARCHAR(50) NOT NULL UNIQUE,
    account_type VARCHAR(20) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    balance NUMERIC(19, 4) NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_account_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(id),

    CONSTRAINT chk_account_type
        CHECK (account_type IN ('CURRENT', 'SAVINGS')),

    CONSTRAINT chk_account_status
        CHECK (status IN ('ACTIVE', 'BLOCKED', 'CLOSED')),

    CONSTRAINT chk_account_balance
        CHECK (balance >= 0)
);


CREATE TABLE beneficiaries (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    beneficiary_account_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_beneficiary_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(id),

    CONSTRAINT fk_beneficiary_account
        FOREIGN KEY (beneficiary_account_id)
        REFERENCES accounts(id),

    CONSTRAINT chk_beneficiary_status
        CHECK (status IN ('ACTIVE', 'INACTIVE')),

    CONSTRAINT uk_customer_beneficiary
        UNIQUE (customer_id, beneficiary_account_id)
);


CREATE TABLE transfer_limits (
    id BIGSERIAL PRIMARY KEY,
    currency VARCHAR(3) NOT NULL UNIQUE,
    per_transaction_limit NUMERIC(19, 4) NOT NULL,
    daily_limit NUMERIC(19, 4) NOT NULL,
    approval_threshold NUMERIC(19, 4) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_per_transaction_limit
        CHECK (per_transaction_limit > 0),

    CONSTRAINT chk_daily_limit
        CHECK (daily_limit > 0),

    CONSTRAINT chk_approval_threshold
        CHECK (approval_threshold > 0)
);


CREATE TABLE transfers (
    id BIGSERIAL PRIMARY KEY,
    transaction_reference VARCHAR(50) NOT NULL UNIQUE,
    source_account_id BIGINT NOT NULL,
    destination_account_id BIGINT NOT NULL,
    beneficiary_id BIGINT NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(30) NOT NULL,
    failure_reason VARCHAR(500),
    initiated_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,

    CONSTRAINT fk_transfer_source_account
        FOREIGN KEY (source_account_id)
        REFERENCES accounts(id),

    CONSTRAINT fk_transfer_destination_account
        FOREIGN KEY (destination_account_id)
        REFERENCES accounts(id),

    CONSTRAINT fk_transfer_beneficiary
        FOREIGN KEY (beneficiary_id)
        REFERENCES beneficiaries(id),

    CONSTRAINT fk_transfer_user
        FOREIGN KEY (initiated_by)
        REFERENCES system_users(id),

    CONSTRAINT chk_transfer_amount
        CHECK (amount > 0),

    CONSTRAINT chk_transfer_status
        CHECK (
            status IN (
                'INITIATED',
                'PENDING_APPROVAL',
                'PROCESSING',
                'COMPLETED',
                'REJECTED',
                'FAILED',
                'REVERSED'
            )
        )
);


CREATE TABLE ledger_entries (
    id BIGSERIAL PRIMARY KEY,
    transfer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    entry_type VARCHAR(10) NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    reference VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_ledger_transfer
        FOREIGN KEY (transfer_id)
        REFERENCES transfers(id),

    CONSTRAINT fk_ledger_account
        FOREIGN KEY (account_id)
        REFERENCES accounts(id),

    CONSTRAINT chk_ledger_entry_type
        CHECK (entry_type IN ('DEBIT', 'CREDIT')),

    CONSTRAINT chk_ledger_amount
        CHECK (amount > 0)
);


CREATE TABLE idempotency_records (
    id BIGSERIAL PRIMARY KEY,
    idempotency_key VARCHAR(255) NOT NULL UNIQUE,
    request_hash VARCHAR(64) NOT NULL,
    transfer_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP,

    CONSTRAINT fk_idempotency_transfer
        FOREIGN KEY (transfer_id)
        REFERENCES transfers(id)
);


CREATE TABLE audit_records (
    id BIGSERIAL PRIMARY KEY,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_reference VARCHAR(100) NOT NULL,
    actor VARCHAR(100) NOT NULL,
    previous_status VARCHAR(30),
    new_status VARCHAR(30),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);


CREATE INDEX idx_accounts_customer_id
    ON accounts(customer_id);

CREATE INDEX idx_beneficiaries_customer_id
    ON beneficiaries(customer_id);

CREATE INDEX idx_transfers_source_account
    ON transfers(source_account_id);

CREATE INDEX idx_transfers_destination_account
    ON transfers(destination_account_id);

CREATE INDEX idx_transfers_status
    ON transfers(status);

CREATE INDEX idx_transfers_created_at
    ON transfers(created_at);

CREATE INDEX idx_ledger_transfer_id
    ON ledger_entries(transfer_id);

CREATE INDEX idx_ledger_account_id
    ON ledger_entries(account_id);

CREATE INDEX idx_audit_entity_reference
    ON audit_records(entity_reference);

CREATE INDEX idx_audit_created_at
    ON audit_records(created_at);