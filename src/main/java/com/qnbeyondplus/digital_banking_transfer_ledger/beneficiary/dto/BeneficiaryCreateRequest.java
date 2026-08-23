package com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class BeneficiaryCreateRequest {

    @Schema(
            description = "Account identifier of the beneficiary",
            example = "2"
    )
    @NotNull(message = "Beneficiary account ID is required")
    private Long beneficiaryAccountId;


    @Schema(
            description = "Beneficiary display name",
            example = "Ahmed Savings Account"
    )
    @NotBlank(message = "Beneficiary name is required")
    private String name;


    public Long getBeneficiaryAccountId() {
        return beneficiaryAccountId;
    }

    public void setBeneficiaryAccountId(Long beneficiaryAccountId) {
        this.beneficiaryAccountId = beneficiaryAccountId;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}