package com.qnbeyondplus.digital_banking_transfer_ledger.transfer.entity;

import com.qnbeyondplus.digital_banking_transfer_ledger.account.entity.Account;
import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.entity.Beneficiary;
import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.entity.SystemUser;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "transfers",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_transfer_reference",
                        columnNames = "transaction_reference"
                )
        }
)
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // =========================================================
    // SOURCE ACCOUNT
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "source_account_id",
            nullable = false
    )
    private Account sourceAccount;


    // =========================================================
    // DESTINATION ACCOUNT
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "destination_account_id",
            nullable = false
    )
    private Account destinationAccount;


    // =========================================================
    // BENEFICIARY
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "beneficiary_id",
            nullable = false
    )
    private Beneficiary beneficiary;


    // =========================================================
    // INITIATED BY
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "initiated_by",
            nullable = false
    )
    private SystemUser initiatedBy;


    // =========================================================
    // AMOUNT
    // =========================================================

    @Column(
            nullable = false,
            precision = 19,
            scale = 4
    )
    private BigDecimal amount;


    // =========================================================
    // CURRENCY
    // =========================================================

    @Column(
            nullable = false,
            length = 3
    )
    private String currency;


    // =========================================================
    // STATUS
    // =========================================================

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 30
    )
    private TransferStatus status;


    // =========================================================
    // TRANSACTION REFERENCE
    // =========================================================

    @Column(
            name = "transaction_reference",
            nullable = false,
            unique = true,
            length = 100
    )
    private String reference;


    // =========================================================
    // CREATED AT
    // =========================================================

    @Column(nullable = false)
    private LocalDateTime createdAt;


    // =========================================================
    // UPDATED AT
    // =========================================================

    @Column(nullable = false)
    private LocalDateTime updatedAt;


    // =========================================================
    // PRE PERSIST
    // =========================================================

    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;

        if (reference == null || reference.isBlank()) {
            reference = generateReference();
        }
    }


    // =========================================================
    // PRE UPDATE
    // =========================================================

    @PreUpdate
    protected void onUpdate() {

        updatedAt = LocalDateTime.now();
    }


    // =========================================================
    // GENERATE REFERENCE
    // =========================================================

    private String generateReference() {

        return "TRF-" + UUID.randomUUID();
    }


    // =========================================================
    // GETTERS
    // =========================================================

    public Long getId() {
        return id;
    }

    public Account getSourceAccount() {
        return sourceAccount;
    }

    public Account getDestinationAccount() {
        return destinationAccount;
    }

    public Beneficiary getBeneficiary() {
        return beneficiary;
    }

    public SystemUser getInitiatedBy() {
        return initiatedBy;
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


    // =========================================================
    // SETTERS
    // =========================================================

    public void setSourceAccount(Account sourceAccount) {
        this.sourceAccount = sourceAccount;
    }

    public void setDestinationAccount(Account destinationAccount) {
        this.destinationAccount = destinationAccount;
    }

    public void setBeneficiary(Beneficiary beneficiary) {
        this.beneficiary = beneficiary;
    }

    public void setInitiatedBy(SystemUser initiatedBy) {
        this.initiatedBy = initiatedBy;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setStatus(TransferStatus status) {
        this.status = status;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }
}