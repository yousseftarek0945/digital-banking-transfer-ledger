package com.qnbeyondplus.digital_banking_transfer_ledger.customer.service;

import com.qnbeyondplus.digital_banking_transfer_ledger.common.exception.BusinessException;
import com.qnbeyondplus.digital_banking_transfer_ledger.common.exception.ResourceNotFoundException;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.dto.CustomerCreateRequest;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.dto.CustomerResponse;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.entity.Customer;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.entity.CustomerStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.repository.CustomerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerCreateRequest request) {

        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(
                    "CUSTOMER_EMAIL_ALREADY_EXISTS",
                    "Customer email already exists"
            );
        }

        if (customerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new BusinessException(
                    "CUSTOMER_PHONE_ALREADY_EXISTS",
                    "Customer phone number already exists"
            );
        }

        Customer customer = new Customer();

        customer.setFullName(request.getFullName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());

        // Never store the raw password in the database
        customer.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        customer.setStatus(CustomerStatus.ACTIVE);

        Customer savedCustomer = customerRepository.save(customer);

        return toResponse(savedCustomer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        return toResponse(customer);
    }

    private CustomerResponse toResponse(Customer customer) {

        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getStatus(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }
}