package com.qnbeyondplus.digital_banking_transfer_ledger.ledger.dto;

import com.qnbeyondplus.digital_banking_transfer_ledger.ledger.entity.LedgerEntry;
import com.qnbeyondplus.digital_banking_transfer_ledger.ledger.entity.LedgerEntryType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LedgerEntryResponse {

    private Long id;
    private Long transferId;
    private Long accountId;
    private LedgerEntryType type;
    private BigDecimal amount;
    private String currency;
    private LocalDateTime createdAt;

    public LedgerEntryResponse() {
    }

    public LedgerEntryResponse(
            Long id,
            Long transferId,
            Long accountId,
            LedgerEntryType type,
            BigDecimal amount,
            String currency,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.transferId = transferId;
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.currency = currency;
        this.createdAt = createdAt;
    }

    public static LedgerEntryResponse fromEntity(LedgerEntry entry) {
        return new LedgerEntryResponse(
                entry.getId(),
                entry.getTransfer().getId(),
                entry.getAccount().getId(),
                entry.getType(),
                entry.getAmount(),
                entry.getCurrency(),
                entry.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public Long getTransferId() {
        return transferId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public LedgerEntryType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}