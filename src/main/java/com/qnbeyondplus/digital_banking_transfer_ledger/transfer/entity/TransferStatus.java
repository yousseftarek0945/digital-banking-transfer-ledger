package com.qnbeyondplus.digital_banking_transfer_ledger.transfer.entity;

public enum TransferStatus {
    INITIATED,
    PENDING_APPROVAL,
    PROCESSING,
    COMPLETED,
    REJECTED,
    FAILED,
    REVERSED
}