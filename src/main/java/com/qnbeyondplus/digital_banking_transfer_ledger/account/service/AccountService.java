package com.qnbeyondplus.digital_banking_transfer_ledger.account.service;

import com.qnbeyondplus.digital_banking_transfer_ledger.account.dto.AccountCreateRequest;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.dto.AccountResponse;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.entity.Account;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.entity.AccountStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.repository.AccountRepository;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.entity.Customer;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.repository.CustomerRepository;
import com.qnbeyondplus.digital_banking_transfer_ledger.common.exception.BusinessException;
import com.qnbeyondplus.digital_banking_transfer_ledger.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.dto.AccountBalanceResponse;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository
    ) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
public AccountBalanceResponse getAccountBalance(Long accountId) {

    Account account = accountRepository.findById(accountId)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Account not found"));

    return new AccountBalanceResponse(
            account.getId(),
            account.getBalance(),
            account.getAvailableBalance(),
            account.getCurrency()
    );
}

    @Transactional(readOnly = true)
public AccountResponse getAccount(Long accountId) {

    Account account = accountRepository.findById(accountId)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Account not found"));

    return toResponse(account);
}

    @Transactional
    public AccountResponse createAccount(
            Long customerId,
            AccountCreateRequest request
    ) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        Account account = new Account();

        account.setAccountNumber(generateAccountNumber());
        account.setAccountType(request.getAccountType());
        account.setStatus(AccountStatus.ACTIVE);

        account.setBalance(BigDecimal.ZERO);
        account.setAvailableBalance(BigDecimal.ZERO);
        account.setCurrency("EGP");

        account.setCustomer(customer);

        Account savedAccount = accountRepository.save(account);

        return toResponse(savedAccount);
    }

    private String generateAccountNumber() {

        String accountNumber;

        do {
            accountNumber = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 12);

        } while (accountRepository.existsByAccountNumber(accountNumber));

        return accountNumber;
    }

    private AccountResponse toResponse(Account account) {

        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getStatus(),
                account.getBalance(),
                account.getAvailableBalance(),
                account.getCurrency(),
                account.getCustomer().getId(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }

    @Transactional(readOnly = true)
public List<AccountResponse> getCustomerAccounts(Long customerId) {

    if (!customerRepository.existsById(customerId)) {
        throw new ResourceNotFoundException("Customer not found");
    }

    return accountRepository.findByCustomerId(customerId)
            .stream()
            .map(this::toResponse)
            .toList();
}
}