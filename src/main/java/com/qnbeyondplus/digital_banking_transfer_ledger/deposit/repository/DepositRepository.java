package com.qnbeyondplus.digital_banking_transfer_ledger.deposit.repository;

import com.qnbeyondplus.digital_banking_transfer_ledger.deposit.entity.Deposit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DepositRepository extends JpaRepository<Deposit, Long> {

    Optional<Deposit> findByReference(String reference);

    boolean existsByReference(String reference);

}