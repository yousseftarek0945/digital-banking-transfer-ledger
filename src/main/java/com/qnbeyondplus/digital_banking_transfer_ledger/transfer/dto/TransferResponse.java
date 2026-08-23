package com.qnbeyondplus.digital_banking_transfer_ledger.transfer.dto;

import com.qnbeyondplus.digital_banking_transfer_ledger.transfer.entity.TransferStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransferResponse {

    private final Long id;
    private final Long sourceAccountId;
    private final Long beneficiaryId;
    private final BigDecimal amount;
    private final String currency;
    private final TransferStatus status;
    private final String reference;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public TransferResponse(
            Long id,
            Long sourceAccountId,
            Long beneficiaryId,
            BigDecimal amount,
            String currency,
            TransferStatus status,
            String reference,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.sourceAccountId = sourceAccountId;
        this.beneficiaryId = beneficiaryId;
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

    public Long getSourceAccountId() {
        return sourceAccountId;
    }

    public Long getBeneficiaryId() {
        return beneficiaryId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public TransferStatus getStatus() {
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