package com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.dto;

import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.entity.BeneficiaryStatus;

import java.time.LocalDateTime;

public class BeneficiaryResponse {

    private final Long id;
    private final Long customerId;
    private final Long beneficiaryAccountId;
    private final String name;
    private final BeneficiaryStatus status;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public BeneficiaryResponse(
            Long id,
            Long customerId,
            Long beneficiaryAccountId,
            String name,
            BeneficiaryStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.customerId = customerId;
        this.beneficiaryAccountId = beneficiaryAccountId;
        this.name = name;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getBeneficiaryAccountId() {
        return beneficiaryAccountId;
    }

    public String getName() {
        return name;
    }

    public BeneficiaryStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}