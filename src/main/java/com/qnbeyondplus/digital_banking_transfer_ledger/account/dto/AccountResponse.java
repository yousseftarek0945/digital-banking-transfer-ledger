package com.qnbeyondplus.digital_banking_transfer_ledger.account.dto;

import com.qnbeyondplus.digital_banking_transfer_ledger.account.entity.AccountStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.entity.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AccountResponse {

    private final Long id;
    private final String accountNumber;
    private final AccountType accountType;
    private final AccountStatus status;
    private final BigDecimal balance;
    private final BigDecimal availableBalance;
    private final String currency;
    private final Long customerId;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public AccountResponse(
            Long id,
            String accountNumber,
            AccountType accountType,
            AccountStatus status,
            BigDecimal balance,
            BigDecimal availableBalance,
            String currency,
            Long customerId,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.status = status;
        this.balance = balance;
        this.availableBalance = availableBalance;
        this.currency = currency;
        this.customerId = customerId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }

    public String getCurrency() {
        return currency;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}