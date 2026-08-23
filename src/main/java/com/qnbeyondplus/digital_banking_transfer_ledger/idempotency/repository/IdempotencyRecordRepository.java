package com.qnbeyondplus.digital_banking_transfer_ledger.idempotency.repository;

import com.qnbeyondplus.digital_banking_transfer_ledger.idempotency.entity.IdempotencyRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IdempotencyRecordRepository
        extends JpaRepository<IdempotencyRecord, Long> {

    Optional<IdempotencyRecord> findByIdempotencyKey(
            String idempotencyKey
    );
}