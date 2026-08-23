package com.qnbeyondplus.digital_banking_transfer_ledger.ledger.repository;

import com.qnbeyondplus.digital_banking_transfer_ledger.ledger.entity.LedgerEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerEntryRepository
        extends JpaRepository<LedgerEntry, Long> {

    Page<LedgerEntry> findByTransferId(Long transferId, Pageable pageable);

    Page<LedgerEntry> findByAccountId(Long accountId, Pageable pageable);
}