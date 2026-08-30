package com.qnbeyondplus.digital_banking_transfer_ledger.account.service;

import com.qnbeyondplus.digital_banking_transfer_ledger.account.entity.Account;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.repository.AccountRepository;
import com.qnbeyondplus.digital_banking_transfer_ledger.transfer.entity.Transfer;
import com.qnbeyondplus.digital_banking_transfer_ledger.transfer.entity.TransferStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class BalanceService {

    private final AccountRepository accountRepository;

    public BalanceService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public void updateBalanceAfterTransfer(Transfer transfer) {

        // =========================================================
        // ONLY COMPLETED TRANSFERS
        // =========================================================

        if (transfer == null) {
            System.out.println("BALANCE SERVICE: Transfer is null");
            return;
        }

        if (transfer.getStatus() != TransferStatus.COMPLETED) {
            System.out.println(
                    "BALANCE SERVICE: Transfer is not COMPLETED. Status = "
                            + transfer.getStatus()
            );
            return;
        }


        // =========================================================
        // GET ACCOUNTS
        // =========================================================

        Account sourceAccount =
                transfer.getSourceAccount();

        Account destinationAccount =
                transfer.getDestinationAccount();


        if (sourceAccount == null) {
            throw new IllegalStateException(
                    "Source account is null"
            );
        }

        if (destinationAccount == null) {
            throw new IllegalStateException(
                    "Destination account is null"
            );
        }


        // =========================================================
        // PREVENT SAME ACCOUNT TRANSFER
        // =========================================================

        if (sourceAccount.getId()
                .equals(destinationAccount.getId())) {

            throw new IllegalStateException(
                    "Source and destination accounts cannot be the same"
            );
        }


        // =========================================================
        // VALIDATE AMOUNT
        // =========================================================

        BigDecimal amount =
                transfer.getAmount();

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalStateException(
                    "Transfer amount must be greater than zero"
            );
        }


        // =========================================================
        // DEBUG INFORMATION
        // =========================================================

        System.out.println("========================================");
        System.out.println("BALANCE SERVICE");
        System.out.println("========================================");

        System.out.println(
                "Transfer ID: " +
                        transfer.getId()
        );

        System.out.println(
                "Transfer Status: " +
                        transfer.getStatus()
        );

        System.out.println(
                "Transfer Amount: " +
                        amount
        );

        System.out.println("----------------------------------------");

        System.out.println(
                "SOURCE ACCOUNT ID: " +
                        sourceAccount.getId()
        );

        System.out.println(
                "SOURCE ACCOUNT NUMBER: " +
                        sourceAccount.getAccountNumber()
        );

        System.out.println(
                "SOURCE BALANCE BEFORE: " +
                        sourceAccount.getBalance()
        );

        System.out.println(
                "SOURCE AVAILABLE BEFORE: " +
                        sourceAccount.getAvailableBalance()
        );

        System.out.println("----------------------------------------");

        System.out.println(
                "DESTINATION ACCOUNT ID: " +
                        destinationAccount.getId()
        );

        System.out.println(
                "DESTINATION ACCOUNT NUMBER: " +
                        destinationAccount.getAccountNumber()
        );

        System.out.println(
                "DESTINATION BALANCE BEFORE: " +
                        destinationAccount.getBalance()
        );

        System.out.println(
                "DESTINATION AVAILABLE BEFORE: " +
                        destinationAccount.getAvailableBalance()
        );

        System.out.println("----------------------------------------");


        // =========================================================
        // CALCULATE NEW BALANCES
        // =========================================================

        BigDecimal newSourceBalance =
                sourceAccount.getBalance()
                        .subtract(amount);

        BigDecimal newSourceAvailableBalance =
                sourceAccount.getAvailableBalance()
                        .subtract(amount);

        BigDecimal newDestinationBalance =
                destinationAccount.getBalance()
                        .add(amount);

        BigDecimal newDestinationAvailableBalance =
                destinationAccount.getAvailableBalance()
                        .add(amount);


        // =========================================================
        // UPDATE SOURCE ACCOUNT
        // =========================================================

        sourceAccount.setBalance(
                newSourceBalance
        );

        sourceAccount.setAvailableBalance(
                newSourceAvailableBalance
        );


        // =========================================================
        // UPDATE DESTINATION ACCOUNT
        // =========================================================

        destinationAccount.setBalance(
                newDestinationBalance
        );

        destinationAccount.setAvailableBalance(
                newDestinationAvailableBalance
        );


        // =========================================================
        // SAVE ACCOUNTS
        // =========================================================

        accountRepository.save(sourceAccount);

        accountRepository.save(destinationAccount);


        // =========================================================
        // AFTER UPDATE
        // =========================================================

        System.out.println(
                "SOURCE BALANCE AFTER: " +
                        sourceAccount.getBalance()
        );

        System.out.println(
                "SOURCE AVAILABLE AFTER: " +
                        sourceAccount.getAvailableBalance()
        );

        System.out.println("----------------------------------------");

        System.out.println(
                "DESTINATION BALANCE AFTER: " +
                        destinationAccount.getBalance()
        );

        System.out.println(
                "DESTINATION AVAILABLE AFTER: " +
                        destinationAccount.getAvailableBalance()
        );

        System.out.println("========================================");
    }
}