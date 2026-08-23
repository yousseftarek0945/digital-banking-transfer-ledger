package com.qnbeyondplus.digital_banking_transfer_ledger.deposit.dto;

import com.qnbeyondplus.digital_banking_transfer_ledger.deposit.entity.DepositStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DepositResponse {

    private final Long id;
    private final Long accountId;
    private final BigDecimal amount;
    private final String currency;
    private final DepositStatus status;
    private final String reference;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public DepositResponse(
            Long id,
            Long accountId,
            BigDecimal amount,
            String currency,
            DepositStatus status,
            String reference,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.accountId = accountId;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.reference = reference;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getAccountId() {
        return accountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public DepositStatus getStatus() {
        return status;
    }

    public String getReference() {
        return reference;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}