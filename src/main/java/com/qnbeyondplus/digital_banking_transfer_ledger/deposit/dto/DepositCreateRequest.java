package com.qnbeyondplus.digital_banking_transfer_ledger.deposit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class DepositCreateRequest {

    @Schema(
            description = "Account identifier that will receive the deposit",
            example = "1"
    )
    @NotNull(message = "Account ID is required")
    private Long accountId;


    @Schema(
            description = "Deposit amount",
            example = "5000.00",
            minimum = "0.01"
    )
    @NotNull(message = "Amount is required")
    @DecimalMin(
            value = "0.01",
            message = "Deposit amount must be greater than zero"
    )
    private BigDecimal amount;


    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }


    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}