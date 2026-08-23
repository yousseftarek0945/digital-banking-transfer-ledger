package com.qnbeyondplus.digital_banking_transfer_ledger.ledger.service;

import com.qnbeyondplus.digital_banking_transfer_ledger.account.entity.Account;
import com.qnbeyondplus.digital_banking_transfer_ledger.ledger.entity.LedgerEntry;
import com.qnbeyondplus.digital_banking_transfer_ledger.ledger.entity.LedgerEntryType;
import com.qnbeyondplus.digital_banking_transfer_ledger.ledger.repository.LedgerEntryRepository;
import com.qnbeyondplus.digital_banking_transfer_ledger.transfer.entity.Transfer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LedgerService {

    private final LedgerEntryRepository ledgerEntryRepository;

    public LedgerService(LedgerEntryRepository ledgerEntryRepository) {
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @Transactional
    public void createTransferEntries(
            Transfer transfer,
            Account sourceAccount,
            Account destinationAccount,
            BigDecimal amount,
            String currency
    ) {

        LedgerEntry debitEntry = new LedgerEntry();

        debitEntry.setTransfer(transfer);
        debitEntry.setAccount(sourceAccount);
        debitEntry.setType(LedgerEntryType.DEBIT);
        debitEntry.setAmount(amount);
        debitEntry.setCurrency(currency);

        LedgerEntry creditEntry = new LedgerEntry();

        creditEntry.setTransfer(transfer);
        creditEntry.setAccount(destinationAccount);
        creditEntry.setType(LedgerEntryType.CREDIT);
        creditEntry.setAmount(amount);
        creditEntry.setCurrency(currency);

        ledgerEntryRepository.saveAll(
                List.of(debitEntry, creditEntry)
        );
    }

    @Transactional(readOnly = true)
    public Page<LedgerEntry> getEntriesByTransferId(
            Long transferId,
            Pageable pageable
    ) {
        return ledgerEntryRepository.findByTransferId(
                transferId,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public Page<LedgerEntry> getEntriesByAccountId(
            Long accountId,
            Pageable pageable
    ) {
        return ledgerEntryRepository.findByAccountId(
                accountId,
                pageable
        );
    }
}