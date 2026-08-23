package com.qnbeyondplus.digital_banking_transfer_ledger.transfer.repository;

import com.qnbeyondplus.digital_banking_transfer_ledger.transfer.entity.Transfer;
import com.qnbeyondplus.digital_banking_transfer_ledger.transfer.entity.TransferStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transfer t
        WHERE t.sourceAccount.id = :accountId
          AND t.status IN (
              com.qnbeyondplus.digital_banking_transfer_ledger.transfer.entity.TransferStatus.COMPLETED,
              com.qnbeyondplus.digital_banking_transfer_ledger.transfer.entity.TransferStatus.PENDING_APPROVAL,
              com.qnbeyondplus.digital_banking_transfer_ledger.transfer.entity.TransferStatus.PROCESSING
          )
          AND t.createdAt >= :startOfDay
          AND t.createdAt < :endOfDay
    """)
    BigDecimal getDailyTransferredAmount(
            @Param("accountId") Long accountId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
    );

    @Query("""
        SELECT t
        FROM Transfer t
        WHERE t.sourceAccount.customer.id = :customerId
           OR t.destinationAccount.customer.id = :customerId
        ORDER BY t.createdAt DESC
    """)

    Page<Transfer> findCustomerTransfers(
        Long customerId,
        Pageable pageable
);
}