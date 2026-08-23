package com.qnbeyondplus.digital_banking_transfer_ledger.transfer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class TransferCreateRequest {

    @Schema(
            description = "Source account identifier used to debit the transfer amount",
            example = "1"
    )
    @NotNull(message = "Source account ID is required")
    private Long sourceAccountId;


    @Schema(
            description = "Beneficiary identifier that receives the transfer",
            example = "5"
    )
    @NotNull(message = "Beneficiary ID is required")
    private Long beneficiaryId;


    @Schema(
            description = "Amount to transfer",
            example = "1000.00",
            minimum = "0.01"
    )
    @NotNull(message = "Amount is required")
    @DecimalMin(
            value = "0.01",
            message = "Transfer amount must be greater than zero"
    )
    private BigDecimal amount;


    public Long getSourceAccountId() {
        return sourceAccountId;
    }

    public void setSourceAccountId(Long sourceAccountId) {
        this.sourceAccountId = sourceAccountId;
    }


    public Long getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(Long beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }


    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}