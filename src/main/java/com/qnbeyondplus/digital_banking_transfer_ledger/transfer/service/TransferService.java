package com.qnbeyondplus.digital_banking_transfer_ledger.transfer.service;

import com.qnbeyondplus.digital_banking_transfer_ledger.account.entity.Account;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.entity.AccountStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.repository.AccountRepository;

import com.qnbeyondplus.digital_banking_transfer_ledger.audit.service.AuditService;

import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.entity.Beneficiary;
import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.entity.BeneficiaryStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.repository.BeneficiaryRepository;

import com.qnbeyondplus.digital_banking_transfer_ledger.common.exception.BusinessException;
import com.qnbeyondplus.digital_banking_transfer_ledger.common.exception.ResourceNotFoundException;

import com.qnbeyondplus.digital_banking_transfer_ledger.idempotency.entity.IdempotencyRecord;
import com.qnbeyondplus.digital_banking_transfer_ledger.idempotency.repository.IdempotencyRecordRepository;

import com.qnbeyondplus.digital_banking_transfer_ledger.ledger.service.LedgerService;

import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.entity.SystemUser;
import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.entity.SystemUserRole;
import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.entity.SystemUserStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.repository.SystemUserRepository;

import com.qnbeyondplus.digital_banking_transfer_ledger.transfer.dto.TransferCreateRequest;
import com.qnbeyondplus.digital_banking_transfer_ledger.transfer.dto.TransferResponse;

import com.qnbeyondplus.digital_banking_transfer_ledger.transfer.entity.Transfer;
import com.qnbeyondplus.digital_banking_transfer_ledger.transfer.entity.TransferStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.transfer.repository.TransferRepository;

import com.qnbeyondplus.digital_banking_transfer_ledger.transferlimit.entity.TransferLimit;
import com.qnbeyondplus.digital_banking_transfer_ledger.transferlimit.repository.TransferLimitRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.service.BalanceService;

import java.util.UUID;


@Service
public class TransferService {

    private final TransferRepository transferRepository;
    private final AccountRepository accountRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final LedgerService ledgerService;
    private final SystemUserRepository systemUserRepository;
    private final TransferLimitRepository transferLimitRepository;
    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final AuditService auditService;
    private final BalanceService balanceService;

    public TransferService(
        TransferRepository transferRepository,
        AccountRepository accountRepository,
        BeneficiaryRepository beneficiaryRepository,
        LedgerService ledgerService,
        SystemUserRepository systemUserRepository,
        TransferLimitRepository transferLimitRepository,
        IdempotencyRecordRepository idempotencyRecordRepository,
        AuditService auditService,
        BalanceService balanceService
    ) {
        this.transferRepository = transferRepository;
    this.accountRepository = accountRepository;
    this.beneficiaryRepository = beneficiaryRepository;
    this.ledgerService = ledgerService;
    this.systemUserRepository = systemUserRepository;
    this.transferLimitRepository = transferLimitRepository;
    this.idempotencyRecordRepository = idempotencyRecordRepository;
    this.auditService = auditService;
    this.balanceService = balanceService;
    }


    // =========================================================
    // CREATE TRANSFER
    // =========================================================

    @Transactional
    public TransferResponse createTransfer(
            TransferCreateRequest request,
            String idempotencyKey
    ) {

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new BusinessException(
                    "IDEMPOTENCY_KEY_REQUIRED",
                    "Idempotency-Key header is required"
            );
        }

        if (request == null) {
            throw new BusinessException(
                    "INVALID_REQUEST",
                    "Transfer request is required"
            );
        }

        String requestHash = generateRequestHash(request);

        var existingRecord =
                idempotencyRecordRepository
                        .findByIdempotencyKey(idempotencyKey);

        if (existingRecord.isPresent()) {

            IdempotencyRecord record = existingRecord.get();

            if (!requestHash.equals(record.getRequestHash())) {
                throw new BusinessException(
                        "IDEMPOTENCY_KEY_REUSED",
                        "Same key used with different payload"
                );
            }

            return toResponse(record.getTransfer());
        }


        // ---------------------------------------------------------
        // AUTHENTICATED USER
        // ---------------------------------------------------------

        SystemUser initiatedBy = getAuthenticatedUser();

        validateActiveUser(initiatedBy);


        // ---------------------------------------------------------
        // VALIDATE REQUEST
        // ---------------------------------------------------------

        validateAmount(request.getAmount());


        Account sourceAccount =
                accountRepository
                        .findById(request.getSourceAccountId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Source account not found"
                                )
                        );

        validateSourceAccount(sourceAccount);


        Beneficiary beneficiary =
                beneficiaryRepository
                        .findById(request.getBeneficiaryId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Beneficiary not found"
                                )
                        );


        validateBeneficiaryOwnership(
                sourceAccount,
                beneficiary
        );


        if (beneficiary.getStatus() != BeneficiaryStatus.ACTIVE) {
            throw new BusinessException(
                    "BENEFICIARY_NOT_ACTIVE",
                    "Beneficiary is inactive"
            );
        }


        Account destinationAccount =
                beneficiary.getBeneficiaryAccount();

        validateDestinationAccount(destinationAccount);

        validateCurrency(
                sourceAccount,
                destinationAccount
        );

        validateSufficientAvailableBalance(
                sourceAccount,
                request.getAmount()
        );


        // ---------------------------------------------------------
        // TRANSFER LIMIT
        // ---------------------------------------------------------

        TransferLimit limit =
                transferLimitRepository
                        .findFirstByCurrencyAndActiveTrue(
                                sourceAccount.getCurrency()
                        )
                        .orElseThrow(() ->
                                new BusinessException(
                                        "LIMIT_NOT_FOUND",
                                        "Transfer limit not configured"
                                )
                        );


        validatePerTransactionLimit(
                request.getAmount(),
                limit
        );

        validateDailyTransferLimit(
                sourceAccount.getId(),
                request.getAmount(),
                limit
        );


        // ---------------------------------------------------------
        // CREATE TRANSFER
        // ---------------------------------------------------------

        Transfer transfer = new Transfer();

        transfer.setSourceAccount(sourceAccount);
        transfer.setDestinationAccount(destinationAccount);
        transfer.setBeneficiary(beneficiary);
        transfer.setAmount(request.getAmount());
        transfer.setCurrency(sourceAccount.getCurrency());

        transfer.setInitiatedBy(initiatedBy);

        transfer.setReference(generateReference());

        transfer.setStatus(TransferStatus.INITIATED);


        Transfer saved =
                transferRepository.save(transfer);


        // ---------------------------------------------------------
        // AUDIT - INITIATED
        // ---------------------------------------------------------

        auditService.log(
                "TRANSFER_INITIATED",
                "TRANSFER",
                saved.getId(),
                initiatedBy.getUsername(),
                null,
                TransferStatus.INITIATED.name()
        );


        // ---------------------------------------------------------
        // APPROVAL REQUIRED
        // ---------------------------------------------------------

        if (requiresApproval(
                request.getAmount(),
                limit
        )) {

            TransferStatus oldStatus =
                    saved.getStatus();

            saved.setStatus(
                    TransferStatus.PENDING_APPROVAL
            );

            saved = transferRepository.save(saved);


            auditService.log(
                    "TRANSFER_PENDING_APPROVAL",
                    "TRANSFER",
                    saved.getId(),
                    initiatedBy.getUsername(),
                    oldStatus.name(),
                    TransferStatus.PENDING_APPROVAL.name()
            );


            saveIdempotencyRecord(
                    idempotencyKey,
                    requestHash,
                    saved
            );


            return toResponse(saved);
        }


        // ---------------------------------------------------------
        // PROCESS DIRECTLY
        // ---------------------------------------------------------

        saved.setStatus(
                TransferStatus.PROCESSING
        );

        saved = transferRepository.save(saved);


        processTransfer(
                saved,
                sourceAccount,
                destinationAccount,
                initiatedBy
        );


        saveIdempotencyRecord(
                idempotencyKey,
                requestHash,
                saved
        );


        return toResponse(saved);
    }


    // =========================================================
    // APPROVE TRANSFER
    // =========================================================

    @Transactional
    public TransferResponse approveTransfer(
            Long transferId
    ) {

        SystemUser approver = getAuthenticatedUser();

        validateApprover(approver);


        Transfer transfer =
                transferRepository
                        .findById(transferId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Transfer not found"
                                )
                        );


        if (transfer.getStatus()
                != TransferStatus.PENDING_APPROVAL) {

            throw new BusinessException(
                    "INVALID_TRANSFER_STATUS",
                    "Only pending transfers can be approved"
            );
        }


        Account sourceAccount =
                transfer.getSourceAccount();

        Account destinationAccount =
                transfer.getDestinationAccount();


        validateSourceAccount(sourceAccount);

        validateDestinationAccount(destinationAccount);

        validateSufficientAvailableBalance(
                sourceAccount,
                transfer.getAmount()
        );


        TransferStatus oldStatus =
                transfer.getStatus();


        transfer.setStatus(
                TransferStatus.PROCESSING
        );

        transfer = transferRepository.save(transfer);


        processTransfer(
                transfer,
                sourceAccount,
                destinationAccount,
                approver
        );


        auditService.log(
                "TRANSFER_APPROVED",
                "TRANSFER",
                transfer.getId(),
                approver.getUsername(),
                oldStatus.name(),
                TransferStatus.COMPLETED.name()
        );


        return toResponse(transfer);
    }


    // =========================================================
    // REJECT TRANSFER
    // =========================================================

    @Transactional
    public TransferResponse rejectTransfer(
            Long transferId
    ) {

        SystemUser approver = getAuthenticatedUser();

        validateApprover(approver);


        Transfer transfer =
                transferRepository
                        .findById(transferId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Transfer not found"
                                )
                        );


        if (transfer.getStatus()
                != TransferStatus.PENDING_APPROVAL) {

            throw new BusinessException(
                    "INVALID_TRANSFER_STATUS",
                    "Only pending transfers can be rejected"
            );
        }


        TransferStatus oldStatus =
                transfer.getStatus();


        transfer.setStatus(
                TransferStatus.REJECTED
        );


        Transfer saved =
                transferRepository.save(transfer);


        auditService.log(
                "TRANSFER_REJECTED",
                "TRANSFER",
                saved.getId(),
                approver.getUsername(),
                oldStatus.name(),
                TransferStatus.REJECTED.name()
        );


        return toResponse(saved);
    }


    // =========================================================
    // REVERSE TRANSFER
    // =========================================================

    @Transactional
    public TransferResponse reverseTransfer(
            Long transferId
    ) {

        SystemUser user = getAuthenticatedUser();

        validateApprover(user);


        Transfer transfer =
                transferRepository
                        .findById(transferId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Transfer not found"
                                )
                        );


        if (transfer.getStatus()
                != TransferStatus.COMPLETED) {

            throw new BusinessException(
                    "INVALID_TRANSFER_STATUS",
                    "Only completed transfers can be reversed"
            );
        }


        Account sourceAccount =
                transfer.getSourceAccount();

        Account destinationAccount =
                transfer.getDestinationAccount();


        validateSourceAccount(sourceAccount);

        validateDestinationAccount(destinationAccount);


        BigDecimal amount =
                transfer.getAmount();


        validateSufficientAvailableBalance(
                destinationAccount,
                amount
        );


        // ---------------------------------------------------------
        // REVERSE DESTINATION ACCOUNT
        // ---------------------------------------------------------

        destinationAccount.setBalance(
                destinationAccount.getBalance()
                        .subtract(amount)
        );

        destinationAccount.setAvailableBalance(
                destinationAccount.getAvailableBalance()
                        .subtract(amount)
        );


        // ---------------------------------------------------------
        // RESTORE SOURCE ACCOUNT
        // ---------------------------------------------------------

        sourceAccount.setBalance(
                sourceAccount.getBalance()
                        .add(amount)
        );

        sourceAccount.setAvailableBalance(
                sourceAccount.getAvailableBalance()
                        .add(amount)
        );


        accountRepository.save(sourceAccount);
        accountRepository.save(destinationAccount);


        // ---------------------------------------------------------
        // COMPENSATING LEDGER ENTRY
        // ---------------------------------------------------------

        ledgerService.createTransferEntries(
                transfer,
                destinationAccount,
                sourceAccount,
                amount,
                transfer.getCurrency()
        );


        TransferStatus oldStatus =
                transfer.getStatus();


        transfer.setStatus(
                TransferStatus.REVERSED
        );


        Transfer saved =
                transferRepository.save(transfer);


        auditService.log(
                "TRANSFER_REVERSED",
                "TRANSFER",
                saved.getId(),
                user.getUsername(),
                oldStatus.name(),
                TransferStatus.REVERSED.name()
        );


        return toResponse(saved);
    }


    // =========================================================
    // PROCESS TRANSFER
    // =========================================================

    private void processTransfer(
            Transfer transfer,
            Account sourceAccount,
            Account destinationAccount,
            SystemUser performedBy
    ) {

        BigDecimal amount =
                transfer.getAmount();


        // ---------------------------------------------------------
        // VALIDATE SUFFICIENT BALANCE
        // ---------------------------------------------------------

        validateSufficientAvailableBalance(
                sourceAccount,
                amount
        );


        // ---------------------------------------------------------
        // DEBIT SOURCE ACCOUNT
        // ---------------------------------------------------------

        sourceAccount.setBalance(
                sourceAccount.getBalance()
                        .subtract(amount)
        );

        sourceAccount.setAvailableBalance(
                sourceAccount.getAvailableBalance()
                        .subtract(amount)
        );


        // ---------------------------------------------------------
        // CREDIT DESTINATION ACCOUNT
        // ---------------------------------------------------------

        destinationAccount.setBalance(
                destinationAccount.getBalance()
                        .add(amount)
        );

        destinationAccount.setAvailableBalance(
                destinationAccount.getAvailableBalance()
                        .add(amount)
        );


        // ---------------------------------------------------------
        // SAVE UPDATED ACCOUNTS
        // ---------------------------------------------------------

        accountRepository.save(sourceAccount);
        accountRepository.save(destinationAccount);

        // Force Hibernate to execute UPDATE statements
        // immediately against the database.
        accountRepository.flush();


        // ---------------------------------------------------------
        // DEBUG - CHECK UPDATED BALANCES
        // ---------------------------------------------------------

        System.out.println("========================================");
        System.out.println("TRANSFER BALANCE UPDATE");
        System.out.println("Transfer ID: " + transfer.getId());
        System.out.println("Amount: " + amount);

        System.out.println(
                "Source Account ID: "
                        + sourceAccount.getId()
        );

        System.out.println(
                "Source Balance: "
                        + sourceAccount.getBalance()
        );

        System.out.println(
                "Source Available Balance: "
                        + sourceAccount.getAvailableBalance()
        );

        System.out.println(
                "Destination Account ID: "
                        + destinationAccount.getId()
        );

        System.out.println(
                "Destination Balance: "
                        + destinationAccount.getBalance()
        );

        System.out.println(
                "Destination Available Balance: "
                        + destinationAccount.getAvailableBalance()
        );

        System.out.println("========================================");


        // ---------------------------------------------------------
        // DOUBLE ENTRY LEDGER
        // ---------------------------------------------------------

        ledgerService.createTransferEntries(
                transfer,
                sourceAccount,
                destinationAccount,
                amount,
                transfer.getCurrency()
        );


        // ---------------------------------------------------------
        // COMPLETE TRANSFER
        // ---------------------------------------------------------

        TransferStatus oldStatus =
                transfer.getStatus();


        transfer.setStatus(
                TransferStatus.COMPLETED
        );


        Transfer saved =
                transferRepository.save(transfer);


        // ---------------------------------------------------------
        // AUDIT - COMPLETED
        // ---------------------------------------------------------

        auditService.log(
                "TRANSFER_COMPLETED",
                "TRANSFER",
                saved.getId(),
                performedBy.getUsername(),
                oldStatus.name(),
                TransferStatus.COMPLETED.name()
        );
    }


    // =========================================================
    // VALIDATE AMOUNT
    // =========================================================

    private void validateAmount(
            BigDecimal amount
    ) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new BusinessException(
                    "INVALID_AMOUNT",
                    "Transfer amount must be greater than zero"
            );
        }
    }


    // =========================================================
    // VALIDATE ACTIVE USER
    // =========================================================

    private void validateActiveUser(
            SystemUser user
    ) {

        if (user == null) {

            throw new BusinessException(
                    "UNAUTHORIZED",
                    "Authenticated user not found"
            );
        }


        if (user.getStatus()
                != SystemUserStatus.ACTIVE) {

            throw new BusinessException(
                    "USER_NOT_ACTIVE",
                    "User is not active"
            );
        }
    }


    // =========================================================
    // VALIDATE SOURCE ACCOUNT
    // =========================================================

    private void validateSourceAccount(
            Account account
    ) {

        if (account == null) {

            throw new BusinessException(
                    "SOURCE_ACCOUNT_NOT_FOUND",
                    "Source account not found"
            );
        }


        if (account.getStatus()
                != AccountStatus.ACTIVE) {

            throw new BusinessException(
                    "SOURCE_ACCOUNT_NOT_ACTIVE",
                    "Source account is not active"
            );
        }


        if (account.getCustomer() == null ||
                account.getCustomer().getId() == null) {

            throw new BusinessException(
                    "ACCOUNT_OWNER_NOT_FOUND",
                    "Source account owner not found"
            );
        }


        validateAccountBalances(account);
    }


    // =========================================================
    // VALIDATE DESTINATION ACCOUNT
    // =========================================================

    private void validateDestinationAccount(
            Account account
    ) {

        if (account == null) {

            throw new BusinessException(
                    "DESTINATION_ACCOUNT_NOT_FOUND",
                    "Destination account not found"
            );
        }


        if (account.getStatus()
                != AccountStatus.ACTIVE) {

            throw new BusinessException(
                    "DESTINATION_ACCOUNT_NOT_ACTIVE",
                    "Destination account is not active"
            );
        }


        validateAccountBalances(account);
    }


    // =========================================================
    // VALIDATE BALANCES
    // =========================================================

    private void validateAccountBalances(
            Account account
    ) {

        if (account.getBalance() == null ||
                account.getAvailableBalance() == null) {

            throw new BusinessException(
                    "BALANCE_NOT_CONFIGURED",
                    "Account balance not configured"
            );
        }


        if (account.getBalance()
                .compareTo(BigDecimal.ZERO) < 0) {

            throw new BusinessException(
                    "INVALID_BALANCE",
                    "Balance cannot be negative"
            );
        }


        if (account.getAvailableBalance()
                .compareTo(BigDecimal.ZERO) < 0) {

            throw new BusinessException(
                    "INVALID_AVAILABLE_BALANCE",
                    "Available balance cannot be negative"
            );
        }


        if (account.getAvailableBalance()
                .compareTo(account.getBalance()) > 0) {

            throw new BusinessException(
                    "INVALID_AVAILABLE_BALANCE",
                    "Available balance exceeds balance"
            );
        }
    }


    // =========================================================
    // VALIDATE CURRENCY
    // =========================================================

    private void validateCurrency(
            Account source,
            Account destination
    ) {

        if (source.getCurrency() == null ||
                destination.getCurrency() == null) {

            throw new BusinessException(
                    "CURRENCY_NOT_CONFIGURED",
                    "Currency is required"
            );
        }


        if (!source.getCurrency()
                .equals(destination.getCurrency())) {

            throw new BusinessException(
                    "CURRENCY_MISMATCH",
                    "Currencies must match"
            );
        }
    }


    // =========================================================
    // VALIDATE BENEFICIARY OWNERSHIP
    // =========================================================

    private void validateBeneficiaryOwnership(
            Account source,
            Beneficiary beneficiary
    ) {

        if (beneficiary.getCustomer() == null ||
                beneficiary.getCustomer().getId() == null) {

            throw new BusinessException(
                    "BENEFICIARY_OWNER_NOT_FOUND",
                    "Beneficiary owner not found"
            );
        }


        if (!source.getCustomer()
                .getId()
                .equals(
                        beneficiary.getCustomer().getId()
                )) {

            throw new BusinessException(
                    "BENEFICIARY_NOT_OWNED_BY_CUSTOMER",
                    "Beneficiary does not belong to customer"
            );
        }
    }


    // =========================================================
    // VALIDATE AVAILABLE BALANCE
    // =========================================================

    private void validateSufficientAvailableBalance(
            Account account,
            BigDecimal amount
    ) {

        validateAccountBalances(account);


        if (account.getAvailableBalance()
                .compareTo(amount) < 0) {

            throw new BusinessException(
                    "INSUFFICIENT_BALANCE",
                    "Insufficient available balance"
            );
        }
    }


    // =========================================================
    // PER TRANSACTION LIMIT
    // =========================================================

    private void validatePerTransactionLimit(
            BigDecimal amount,
            TransferLimit limit
    ) {

        if (limit.getPerTransactionLimit() == null) {

            throw new BusinessException(
                    "LIMIT_NOT_CONFIGURED",
                    "Transaction limit missing"
            );
        }


        if (amount.compareTo(
                limit.getPerTransactionLimit()
        ) > 0) {

            throw new BusinessException(
                    "PER_TRANSACTION_LIMIT_EXCEEDED",
                    "Transaction limit exceeded"
            );
        }
    }


    // =========================================================
    // DAILY TRANSFER LIMIT
    // =========================================================

    private void validateDailyTransferLimit(
            Long accountId,
            BigDecimal amount,
            TransferLimit limit
    ) {

        if (limit.getDailyTransferLimit() == null) {

            throw new BusinessException(
                    "LIMIT_NOT_CONFIGURED",
                    "Daily transfer limit missing"
            );
        }


        LocalDateTime start =
                LocalDate.now().atStartOfDay();

        LocalDateTime end =
                start.plusDays(1);


        BigDecimal transferred =
                transferRepository.getDailyTransferredAmount(
                        accountId,
                        start,
                        end
                );


        if (transferred == null) {
            transferred = BigDecimal.ZERO;
        }


        if (transferred
                .add(amount)
                .compareTo(
                        limit.getDailyTransferLimit()
                ) > 0) {

            throw new BusinessException(
                    "DAILY_LIMIT_EXCEEDED",
                    "Daily transfer limit exceeded"
            );
        }
    }


    // =========================================================
    // APPROVAL CHECK
    // =========================================================

    private boolean requiresApproval(
            BigDecimal amount,
            TransferLimit limit
    ) {

        if (limit.getApprovalThreshold() == null) {
            return false;
        }


        return amount.compareTo(
                limit.getApprovalThreshold()
        ) > 0;
    }


    // =========================================================
    // IDEMPOTENCY
    // =========================================================

    private void saveIdempotencyRecord(
            String key,
            String hash,
            Transfer transfer
    ) {

        IdempotencyRecord record =
                new IdempotencyRecord();


        record.setIdempotencyKey(key);
        record.setRequestHash(hash);
        record.setTransfer(transfer);


        idempotencyRecordRepository.save(record);
    }


    // =========================================================
    // AUTHENTICATED USER
    // =========================================================

    private SystemUser getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();


        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new BusinessException(
                    "UNAUTHORIZED",
                    "Authentication required"
            );
        }


        String username =
                authentication.getName();

        System.out.println(
                "AUTHENTICATED USERNAME: "
                        + username
        );


        if (username == null ||
                username.isBlank() ||
                "anonymousUser".equalsIgnoreCase(username)) {

            throw new BusinessException(
                    "UNAUTHORIZED",
                    "Authentication required"
            );
        }


        return systemUserRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "System user not found: " + username
                        )
                );
    }


    // =========================================================
    // VALIDATE APPROVER
    // =========================================================

    private void validateApprover(
            SystemUser user
    ) {

        validateActiveUser(user);


        if (user.getRole()
                != SystemUserRole.APPROVER) {

            throw new BusinessException(
                    "FORBIDDEN",
                    "Approver role required"
            );
        }
    }


    // =========================================================
    // GENERATE REFERENCE
    // =========================================================

    private String generateReference() {

        return "TRF-" + UUID.randomUUID();
    }


    // =========================================================
    // REQUEST HASH
    // =========================================================

    private String generateRequestHash(
            TransferCreateRequest request
    ) {

        String payload =
                request.getSourceAccountId()
                        + ":"
                        + request.getBeneficiaryId()
                        + ":"
                        + request.getAmount();


        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");


            byte[] hash =
                    digest.digest(
                            payload.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );


            StringBuilder result =
                    new StringBuilder();


            for (byte b : hash) {

                String hex =
                        Integer.toHexString(
                                0xff & b
                        );


                if (hex.length() == 1) {
                    result.append('0');
                }


                result.append(hex);
            }


            return result.toString();


        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "SHA-256 algorithm not available",
                    e
            );
        }
    }


    // =========================================================
    // GET CUSTOMER TRANSFERS
    // =========================================================

    @Transactional(readOnly = true)
    public Page<TransferResponse> getCustomerTransfers(
            Long customerId,
            Pageable pageable
    ) {

        Page<Transfer> transfers =
                transferRepository.findCustomerTransfers(
                        customerId,
                        pageable
                );


        return transfers.map(
                this::toResponse
        );
    }


    // =========================================================
    // GET TRANSFER
    // =========================================================

    @Transactional(readOnly = true)
    public TransferResponse getTransfer(
            Long transferId
    ) {

        Transfer transfer =
                transferRepository
                        .findById(transferId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Transfer not found"
                                )
                        );


        return toResponse(transfer);
    }


    // =========================================================
    // RESPONSE
    // =========================================================

    private TransferResponse toResponse(
            Transfer transfer
    ) {

        return new TransferResponse(
                transfer.getId(),
                transfer.getSourceAccount().getId(),
                transfer.getBeneficiary().getId(),
                transfer.getAmount(),
                transfer.getCurrency(),
                transfer.getStatus(),
                transfer.getReference(),
                transfer.getCreatedAt(),
                transfer.getUpdatedAt()
        );
    }
}