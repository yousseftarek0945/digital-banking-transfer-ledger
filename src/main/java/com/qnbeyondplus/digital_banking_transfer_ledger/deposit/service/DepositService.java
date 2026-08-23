package com.qnbeyondplus.digital_banking_transfer_ledger.deposit.service;

import com.qnbeyondplus.digital_banking_transfer_ledger.account.entity.Account;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.repository.AccountRepository;
import com.qnbeyondplus.digital_banking_transfer_ledger.common.exception.BusinessException;
import com.qnbeyondplus.digital_banking_transfer_ledger.common.exception.ResourceNotFoundException;
import com.qnbeyondplus.digital_banking_transfer_ledger.deposit.dto.DepositCreateRequest;
import com.qnbeyondplus.digital_banking_transfer_ledger.deposit.dto.DepositResponse;
import com.qnbeyondplus.digital_banking_transfer_ledger.deposit.entity.Deposit;
import com.qnbeyondplus.digital_banking_transfer_ledger.deposit.entity.DepositStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.deposit.repository.DepositRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DepositService {

    private final DepositRepository depositRepository;
    private final AccountRepository accountRepository;

    public DepositService(
            DepositRepository depositRepository,
            AccountRepository accountRepository
    ) {
        this.depositRepository = depositRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public DepositResponse createDeposit(DepositCreateRequest request) {

        Account account = accountRepository
                .findById(request.getAccountId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account not found"));

        if (account.getStatus() == null ||
                !account.getStatus().name().equals("ACTIVE")) {

            throw new BusinessException(
                    "ACCOUNT_NOT_ACTIVE",
                    "Account is not active"
            );
        }

        account.setBalance(
                account.getBalance()
                        .add(request.getAmount())
        );

        account.setAvailableBalance(
                account.getAvailableBalance()
                        .add(request.getAmount())
        );

        accountRepository.save(account);

        Deposit deposit = new Deposit();

        deposit.setAccount(account);
        deposit.setAmount(request.getAmount());
        deposit.setCurrency(account.getCurrency());
        deposit.setStatus(DepositStatus.COMPLETED);
        deposit.setReference(generateReference());

        Deposit savedDeposit = depositRepository.save(deposit);

        return toResponse(savedDeposit);
    }

    private String generateReference() {
        return "DEP-" + UUID.randomUUID();
    }

    private DepositResponse toResponse(Deposit deposit) {

        return new DepositResponse(
                deposit.getId(),
                deposit.getAccount().getId(),
                deposit.getAmount(),
                deposit.getCurrency(),
                deposit.getStatus(),
                deposit.getReference(),
                deposit.getCreatedAt(),
                deposit.getUpdatedAt()
        );
    }
}