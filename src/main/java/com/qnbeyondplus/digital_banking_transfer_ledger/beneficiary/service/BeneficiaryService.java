package com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.service;

import com.qnbeyondplus.digital_banking_transfer_ledger.account.entity.Account;
import com.qnbeyondplus.digital_banking_transfer_ledger.account.repository.AccountRepository;
import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.dto.BeneficiaryCreateRequest;
import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.dto.BeneficiaryResponse;
import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.entity.Beneficiary;
import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.entity.BeneficiaryStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.repository.BeneficiaryRepository;
import com.qnbeyondplus.digital_banking_transfer_ledger.common.exception.BusinessException;
import com.qnbeyondplus.digital_banking_transfer_ledger.common.exception.ResourceNotFoundException;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.entity.Customer;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;

    public BeneficiaryService(
            BeneficiaryRepository beneficiaryRepository,
            CustomerRepository customerRepository,
            AccountRepository accountRepository
    ) {
        this.beneficiaryRepository = beneficiaryRepository;
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
public List<BeneficiaryResponse> getCustomerBeneficiaries(Long customerId) {

    if (!customerRepository.existsById(customerId)) {
        throw new ResourceNotFoundException("Customer not found");
    }

    return beneficiaryRepository.findByCustomerId(customerId)
            .stream()
            .map(this::toResponse)
            .toList();
}

    @Transactional
    public BeneficiaryResponse createBeneficiary(
            Long customerId,
            BeneficiaryCreateRequest request
    ) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        Account account = accountRepository.findById(
                request.getBeneficiaryAccountId()
        ).orElseThrow(() ->
                new ResourceNotFoundException("Beneficiary account not found"));

        if (beneficiaryRepository
                .existsByCustomerIdAndBeneficiaryAccountId(
                        customerId,
                        request.getBeneficiaryAccountId()
                )) {

            throw new BusinessException(
                    "BENEFICIARY_ALREADY_EXISTS",
                    "This account is already a beneficiary"
            );
        }

        Beneficiary beneficiary = new Beneficiary();

        beneficiary.setCustomer(customer);
        beneficiary.setBeneficiaryAccount(account);
        beneficiary.setName(request.getName());
        beneficiary.setStatus(BeneficiaryStatus.ACTIVE);

        Beneficiary savedBeneficiary =
                beneficiaryRepository.save(beneficiary);

        return toResponse(savedBeneficiary);
    }

    private BeneficiaryResponse toResponse(Beneficiary beneficiary) {

        return new BeneficiaryResponse(
                beneficiary.getId(),
                beneficiary.getCustomer().getId(),
                beneficiary.getBeneficiaryAccount().getId(),
                beneficiary.getName(),
                beneficiary.getStatus(),
                beneficiary.getCreatedAt(),
                beneficiary.getUpdatedAt()
        );
    }
}