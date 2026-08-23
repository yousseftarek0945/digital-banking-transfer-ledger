package com.qnbeyondplus.digital_banking_transfer_ledger.account.dto;

import java.math.BigDecimal;

public class AccountBalanceResponse {

    private final Long accountId;
    private final BigDecimal balance;
    private final BigDecimal availableBalance;
    private final String currency;

    public AccountBalanceResponse(
            Long accountId,
            BigDecimal balance,
            BigDecimal availableBalance,
            String currency
    ) {
        this.accountId = accountId;
        this.balance = balance;
        this.availableBalance = availableBalance;
        this.currency = currency;
    }

    public Long getAccountId() {
        return accountId;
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
}