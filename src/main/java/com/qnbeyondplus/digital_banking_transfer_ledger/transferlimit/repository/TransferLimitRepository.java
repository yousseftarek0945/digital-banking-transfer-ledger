package com.qnbeyondplus.digital_banking_transfer_ledger.transferlimit.repository;

import com.qnbeyondplus.digital_banking_transfer_ledger.transferlimit.entity.TransferLimit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransferLimitRepository
        extends JpaRepository<TransferLimit, Long> {

    Optional<TransferLimit> findFirstByCurrencyAndActiveTrue(String currency);
}