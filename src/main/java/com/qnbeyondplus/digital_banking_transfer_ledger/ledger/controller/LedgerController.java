package com.qnbeyondplus.digital_banking_transfer_ledger.ledger.controller;

import com.qnbeyondplus.digital_banking_transfer_ledger.ledger.dto.LedgerEntryResponse;
import com.qnbeyondplus.digital_banking_transfer_ledger.ledger.service.LedgerService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping("/accounts/{accountId}/ledger")
    public ResponseEntity<Page<LedgerEntryResponse>> getAccountLedger(
            @PathVariable Long accountId,
            @PageableDefault(size = 20, sort = "createdAt")
            Pageable pageable
    ) {

        Page<LedgerEntryResponse> response =
                ledgerService.getEntriesByAccountId(accountId, pageable)
                        .map(LedgerEntryResponse::fromEntity);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/transfers/{transferId}/ledger-entries")
    public ResponseEntity<Page<LedgerEntryResponse>> getTransferLedger(
            @PathVariable Long transferId,
            @PageableDefault(size = 20, sort = "createdAt")
            Pageable pageable
    ) {

        Page<LedgerEntryResponse> response =
                ledgerService.getEntriesByTransferId(transferId, pageable)
                        .map(LedgerEntryResponse::fromEntity);

        return ResponseEntity.ok(response);
    }
}