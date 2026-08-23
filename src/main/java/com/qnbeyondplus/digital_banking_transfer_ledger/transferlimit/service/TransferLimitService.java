package com.qnbeyondplus.digital_banking_transfer_ledger.transferlimit.service;

import com.qnbeyondplus.digital_banking_transfer_ledger.common.exception.ResourceNotFoundException;
import com.qnbeyondplus.digital_banking_transfer_ledger.transferlimit.entity.TransferLimit;
import com.qnbeyondplus.digital_banking_transfer_ledger.transferlimit.repository.TransferLimitRepository;
import org.springframework.stereotype.Service;

@Service
public class TransferLimitService {

    private final TransferLimitRepository transferLimitRepository;

    public TransferLimitService(
            TransferLimitRepository transferLimitRepository
    ) {
        this.transferLimitRepository = transferLimitRepository;
    }

    public TransferLimit getActiveLimit(String currency) {

        return transferLimitRepository
                .findFirstByCurrencyAndActiveTrue(currency)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No active transfer limit found for currency "
                                        + currency
                        )
                );
    }
}