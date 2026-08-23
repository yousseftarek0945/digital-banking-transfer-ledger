package com.qnbeyondplus.digital_banking_transfer_ledger.account.dto;

import com.qnbeyondplus.digital_banking_transfer_ledger.account.entity.AccountType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public class AccountCreateRequest {

    @Schema(
            description = "Type of the bank account",
            example = "SAVINGS"
    )
    @NotNull(message = "Account type is required")
    private AccountType accountType;


    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }
}