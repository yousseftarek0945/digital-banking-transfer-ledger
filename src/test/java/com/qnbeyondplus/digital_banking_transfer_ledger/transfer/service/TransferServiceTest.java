package com.qnbeyondplus.digital_banking_transfer_ledger.transfer.service;

import com.qnbeyondplus.digital_banking_transfer_ledger.account.entity.Account;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.entity.AccountStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.repository.AccountRepository;
import com.qnbeyondplus.digital_banking_transfer_ledger.audit.service.AuditService;
import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.entity.Beneficiary;
import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.entity.BeneficiaryStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.repository.BeneficiaryRepository;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.entity.Customer;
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

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TransferServiceTest {

    @Mock
    private TransferRepository transferRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private BeneficiaryRepository beneficiaryRepository;

    @Mock
    private LedgerService ledgerService;

    @Mock
    private SystemUserRepository systemUserRepository;

    @Mock
    private TransferLimitRepository transferLimitRepository;

    @Mock
    private IdempotencyRecordRepository idempotencyRecordRepository;

    @Mock
    private AuditService auditService;

    private TransferService transferService;

    private SystemUser customerUser;
    private SystemUser approver;

    private Account sourceAccount;
    private Account destinationAccount;

    private Beneficiary beneficiary;

    private TransferLimit transferLimit;

    @BeforeEach
    void setUp() {

        transferService = new TransferService(
                transferRepository,
                accountRepository,
                beneficiaryRepository,
                ledgerService,
                systemUserRepository,
                transferLimitRepository,
                idempotencyRecordRepository,
                auditService,
                null
        );

        customerUser = new SystemUser();
        customerUser.setUsername("customer");
        customerUser.setPassword("password");
        customerUser.setRole(SystemUserRole.CUSTOMER);
        customerUser.setStatus(SystemUserStatus.ACTIVE);

        approver = new SystemUser();
        approver.setUsername("approver");
        approver.setPassword("password");
        approver.setRole(SystemUserRole.APPROVER);
        approver.setStatus(SystemUserStatus.ACTIVE);

        sourceAccount = mock(Account.class);
        destinationAccount = mock(Account.class);

        beneficiary = mock(Beneficiary.class);
        transferLimit = mock(TransferLimit.class);

        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticate(String username) {

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        List.of()
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }

    private TransferCreateRequest createRequest(
            Long sourceId,
            Long beneficiaryId,
            String amount
    ) {

        TransferCreateRequest request =
                new TransferCreateRequest();

        request.setSourceAccountId(sourceId);
        request.setBeneficiaryId(beneficiaryId);
        request.setAmount(new BigDecimal(amount));

        return request;
    }

    private Customer mockCustomer(Long id) {

        Customer customer = mock(Customer.class);

        lenient().when(customer.getId())
                .thenReturn(id);

        return customer;
    }

    private void setupValidSourceAccount() {

        Customer customer = mockCustomer(1L);

        lenient().when(sourceAccount.getCustomer())
                .thenReturn(customer);

        lenient().when(sourceAccount.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        lenient().when(sourceAccount.getBalance())
                .thenReturn(new BigDecimal("10000"));

        lenient().when(sourceAccount.getAvailableBalance())
                .thenReturn(new BigDecimal("10000"));

        lenient().when(sourceAccount.getCurrency())
                .thenReturn("EGP");

        lenient().when(sourceAccount.getId())
                .thenReturn(1L);
    }

    private void setupValidBeneficiary() {

        Customer customer = mockCustomer(1L);

        lenient().when(beneficiary.getCustomer())
                .thenReturn(customer);

        lenient().when(beneficiary.getStatus())
                .thenReturn(BeneficiaryStatus.ACTIVE);

        lenient().when(beneficiary.getBeneficiaryAccount())
                .thenReturn(destinationAccount);

        lenient().when(beneficiary.getId())
                .thenReturn(2L);

        lenient().when(destinationAccount.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        lenient().when(destinationAccount.getBalance())
                .thenReturn(new BigDecimal("500"));

        lenient().when(destinationAccount.getAvailableBalance())
                .thenReturn(new BigDecimal("500"));

        lenient().when(destinationAccount.getCurrency())
                .thenReturn("EGP");

        lenient().when(destinationAccount.getId())
                .thenReturn(2L);
    }

    private void setupValidTransferLimit(
            String perTransaction,
            String daily,
            String approval
    ) {

        lenient().when(transferLimit.getPerTransactionLimit())
                .thenReturn(new BigDecimal(perTransaction));

        lenient().when(transferLimit.getDailyTransferLimit())
                .thenReturn(new BigDecimal(daily));

        lenient().when(transferLimit.getApprovalThreshold())
                .thenReturn(new BigDecimal(approval));

        lenient().when(
                transferLimitRepository
                        .findFirstByCurrencyAndActiveTrue("EGP")
        )
                .thenReturn(Optional.of(transferLimit));
    }

    private void setupReverseAccounts() {

        Customer customer = mockCustomer(1L);

        lenient().when(sourceAccount.getCustomer())
                .thenReturn(customer);

        lenient().when(sourceAccount.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        lenient().when(sourceAccount.getBalance())
                .thenReturn(new BigDecimal("1000"));

        lenient().when(sourceAccount.getAvailableBalance())
                .thenReturn(new BigDecimal("1000"));

        lenient().when(sourceAccount.getCurrency())
                .thenReturn("EGP");

        lenient().when(sourceAccount.getId())
                .thenReturn(1L);

        lenient().when(destinationAccount.getCustomer())
                .thenReturn(customer);

        lenient().when(destinationAccount.getStatus())
                .thenReturn(AccountStatus.ACTIVE);

        lenient().when(destinationAccount.getBalance())
                .thenReturn(new BigDecimal("500"));

        lenient().when(destinationAccount.getAvailableBalance())
                .thenReturn(new BigDecimal("500"));

        lenient().when(destinationAccount.getCurrency())
                .thenReturn("EGP");

        lenient().when(destinationAccount.getId())
                .thenReturn(2L);
    }

    private Transfer createTransferMock() {

        Transfer transfer = new Transfer();

        transfer.setAmount(
                new BigDecimal("100")
        );

        transfer.setCurrency("EGP");

        transfer.setReference(
                "TRF-TEST-001"
        );

        transfer.setStatus(
                TransferStatus.COMPLETED
        );

        Account source = new Account();

        source.setBalance(
                new BigDecimal("1000")
        );

        source.setAvailableBalance(
                new BigDecimal("1000")
        );

        source.setStatus(
                AccountStatus.ACTIVE
        );

        Account destination = new Account();

        destination.setBalance(
                new BigDecimal("500")
        );

        destination.setAvailableBalance(
                new BigDecimal("500")
        );

        destination.setStatus(
                AccountStatus.ACTIVE
        );

        Customer customer = mock(Customer.class);

        lenient().when(customer.getId())
                .thenReturn(1L);

        source.setCustomer(customer);

        Beneficiary localBeneficiary =
                new Beneficiary();

        localBeneficiary.setCustomer(customer);

        transfer.setSourceAccount(source);
        transfer.setDestinationAccount(destination);
        transfer.setBeneficiary(localBeneficiary);

        return transfer;
    }

    // =========================================================
    // CREATE TRANSFER
    // =========================================================

    @Test
    void createTransfer_shouldCompleteSuccessfulTransfer() {

        authenticate("customer");

        TransferCreateRequest request =
                createRequest(
                        1L,
                        2L,
                        "100.00"
                );

        when(
                idempotencyRecordRepository
                        .findByIdempotencyKey("key-1")
        )
                .thenReturn(Optional.empty());

        when(
                systemUserRepository
                        .findByUsername("customer")
        )
                .thenReturn(Optional.of(customerUser));

        when(
                accountRepository.findById(1L)
        )
                .thenReturn(Optional.of(sourceAccount));

        setupValidSourceAccount();

        setupValidBeneficiary();

        when(
                beneficiaryRepository.findById(2L)
        )
                .thenReturn(Optional.of(beneficiary));

        setupValidTransferLimit(
                "10000",
                "50000",
                "5000"
        );

        when(
                transferRepository.getDailyTransferredAmount(
                        anyLong(),
                        any(),
                        any()
                )
        )
                .thenReturn(BigDecimal.ZERO);

        when(
                transferRepository.save(
                        any(Transfer.class)
                )
        )
                .thenAnswer(invocation -> {

                    Transfer transfer =
                            invocation.getArgument(0);

                    try {

                        var field =
                                Transfer.class
                                        .getDeclaredField("id");

                        field.setAccessible(true);
                        field.set(transfer, 1L);

                    } catch (Exception e) {

                        throw new RuntimeException(e);
                    }

                    return transfer;
                });

        TransferResponse response =
                transferService.createTransfer(
                        request,
                        "key-1"
                );

        assertNotNull(response);

        assertEquals(
                new BigDecimal("100.00"),
                response.getAmount()
        );

        assertEquals(
                "EGP",
                response.getCurrency()
        );

        assertEquals(
                TransferStatus.COMPLETED,
                response.getStatus()
        );

        verify(ledgerService)
                .createTransferEntries(
                        any(Transfer.class),
                        eq(sourceAccount),
                        eq(destinationAccount),
                        eq(new BigDecimal("100.00")),
                        eq("EGP")
                );

        verify(idempotencyRecordRepository)
                .save(
                        any(IdempotencyRecord.class)
                );
    }

    // =========================================================
    // APPROVE TRANSFER
    // =========================================================

    @Test
    void approveTransfer_shouldCompletePendingTransfer() {

        authenticate("approver");

        Transfer transfer =
                mock(Transfer.class);

        when(
                systemUserRepository
                        .findByUsername("approver")
        )
                .thenReturn(Optional.of(approver));

        when(
                transferRepository.findById(1L)
        )
                .thenReturn(Optional.of(transfer));

        /*
         * Service calls getStatus() multiple times:
         *
         * 1. Check PENDING_APPROVAL
         * 2. Read oldStatus
         * 3. Response after processing
         */
        when(transfer.getStatus())
                .thenReturn(
                        TransferStatus.PENDING_APPROVAL,
                        TransferStatus.PENDING_APPROVAL,
                        TransferStatus.COMPLETED
                );

        when(transfer.getSourceAccount())
                .thenReturn(sourceAccount);

        when(transfer.getDestinationAccount())
                .thenReturn(destinationAccount);

        when(transfer.getAmount())
                .thenReturn(new BigDecimal("100"));

        when(transfer.getCurrency())
                .thenReturn("EGP");

        when(transfer.getBeneficiary())
                .thenReturn(beneficiary);

        when(beneficiary.getId())
                .thenReturn(2L);

        when(transfer.getId())
                .thenReturn(1L);

        when(transfer.getReference())
                .thenReturn("TRF-TEST-001");

        when(transfer.getCreatedAt())
                .thenReturn(null);

        when(transfer.getUpdatedAt())
                .thenReturn(null);

        setupReverseAccounts();

        when(
                transferRepository.save(transfer)
        )
                .thenReturn(transfer);

        TransferResponse response =
                transferService.approveTransfer(1L);

        verify(ledgerService)
                .createTransferEntries(
                        eq(transfer),
                        eq(sourceAccount),
                        eq(destinationAccount),
                        eq(new BigDecimal("100")),
                        eq("EGP")
                );

        verify(transfer)
                .setStatus(
                        TransferStatus.PROCESSING
                );

        assertNotNull(response);

        assertEquals(
                TransferStatus.COMPLETED,
                response.getStatus()
        );
    }

    // =========================================================
    // REJECT TRANSFER
    // =========================================================

    @Test
    void rejectTransfer_shouldRejectPendingTransfer() {

        authenticate("approver");

        Transfer transfer =
                mock(Transfer.class);

        when(
                systemUserRepository
                        .findByUsername("approver")
        )
                .thenReturn(Optional.of(approver));

        when(
                transferRepository.findById(1L)
        )
                .thenReturn(Optional.of(transfer));

        /*
         * getStatus() is called:
         *
         * 1. Validate pending status
         * 2. Capture oldStatus
         * 3. Build response
         */
        when(transfer.getStatus())
                .thenReturn(
                        TransferStatus.PENDING_APPROVAL,
                        TransferStatus.PENDING_APPROVAL,
                        TransferStatus.REJECTED
                );

        when(transfer.getId())
                .thenReturn(1L);

        when(transfer.getSourceAccount())
                .thenReturn(sourceAccount);

        when(transfer.getBeneficiary())
                .thenReturn(beneficiary);

        when(sourceAccount.getId())
                .thenReturn(1L);

        when(beneficiary.getId())
                .thenReturn(2L);

        when(transfer.getAmount())
                .thenReturn(
                        new BigDecimal("100")
                );

        when(transfer.getCurrency())
                .thenReturn("EGP");

        when(transfer.getReference())
                .thenReturn("TRF-TEST-001");

        when(transfer.getCreatedAt())
                .thenReturn(null);

        when(transfer.getUpdatedAt())
                .thenReturn(null);

        when(
                transferRepository.save(transfer)
        )
                .thenReturn(transfer);

        TransferResponse response =
                transferService.rejectTransfer(1L);

        verify(transfer)
                .setStatus(
                        TransferStatus.REJECTED
                );

        verify(transferRepository)
                .save(transfer);

        verify(auditService)
                .log(
                        eq("TRANSFER_REJECTED"),
                        eq("TRANSFER"),
                        eq(1L),
                        eq("approver"),
                        eq(
                                TransferStatus
                                        .PENDING_APPROVAL
                                        .name()
                        ),
                        eq(
                                TransferStatus
                                        .REJECTED
                                        .name()
                        )
                );

        assertNotNull(response);

        assertEquals(
                TransferStatus.REJECTED,
                response.getStatus()
        );
    }

    // =========================================================
    // REVERSE TRANSFER
    // =========================================================

    @Test
    void reverseTransfer_shouldReverseCompletedTransfer() {

        authenticate("approver");

        Transfer transfer =
                mock(Transfer.class);

        when(
                systemUserRepository
                        .findByUsername("approver")
        )
                .thenReturn(Optional.of(approver));

        when(
                transferRepository.findById(1L)
        )
                .thenReturn(Optional.of(transfer));

        /*
         * getStatus() is called:
         *
         * 1. Validate COMPLETED
         * 2. Capture oldStatus
         * 3. Build response after REVERSED
         */
        when(transfer.getStatus())
                .thenReturn(
                        TransferStatus.COMPLETED,
                        TransferStatus.COMPLETED,
                        TransferStatus.REVERSED
                );

        when(transfer.getId())
                .thenReturn(1L);

        when(transfer.getSourceAccount())
                .thenReturn(sourceAccount);

        when(transfer.getDestinationAccount())
                .thenReturn(destinationAccount);

        when(transfer.getAmount())
                .thenReturn(
                        new BigDecimal("100")
                );

        when(transfer.getCurrency())
                .thenReturn("EGP");

        when(transfer.getBeneficiary())
                .thenReturn(beneficiary);

        when(beneficiary.getId())
                .thenReturn(2L);

        when(transfer.getReference())
                .thenReturn("TRF-TEST-001");

        when(transfer.getCreatedAt())
                .thenReturn(null);

        when(transfer.getUpdatedAt())
                .thenReturn(null);

        setupReverseAccounts();

        when(
                transferRepository.save(transfer)
        )
                .thenReturn(transfer);

        TransferResponse response =
                transferService.reverseTransfer(1L);

        verify(ledgerService)
                .createTransferEntries(
                        eq(transfer),
                        eq(destinationAccount),
                        eq(sourceAccount),
                        eq(new BigDecimal("100")),
                        eq("EGP")
                );

        verify(transfer)
                .setStatus(
                        TransferStatus.REVERSED
                );

        verify(transferRepository)
                .save(transfer);

        assertNotNull(response);

        assertEquals(
                TransferStatus.REVERSED,
                response.getStatus()
        );
    }

    // =========================================================
    // GET TRANSFER
    // =========================================================

    @Test
    void getTransfer_shouldReturnTransfer() {

        Transfer transfer =
                createTransferMock();

        when(
                transferRepository.findById(1L)
        )
                .thenReturn(
                        Optional.of(transfer)
                );

        TransferResponse response =
                transferService.getTransfer(1L);

        assertNotNull(response);

        assertEquals(
                new BigDecimal("100"),
                response.getAmount()
        );

        assertEquals(
                "EGP",
                response.getCurrency()
        );
    }

    // =========================================================
    // GET CUSTOMER TRANSFERS
    // =========================================================

    @Test
    void getCustomerTransfers_shouldReturnPagedTransfers() {

        PageRequest pageable =
                PageRequest.of(0, 10);

        Transfer transfer =
                createTransferMock();

        when(
                transferRepository.findCustomerTransfers(
                        eq(1L),
                        eq(pageable)
                )
        )
                .thenReturn(
                        new PageImpl<>(
                                List.of(transfer)
                        )
                );

        var result =
                transferService.getCustomerTransfers(
                        1L,
                        pageable
                );

        assertNotNull(result);

        assertEquals(
                1,
                result.getTotalElements()
        );
    }
}