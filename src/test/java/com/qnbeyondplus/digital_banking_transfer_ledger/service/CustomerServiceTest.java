package com.qnbeyondplus.digital_banking_transfer_ledger.service;

import com.qnbeyondplus.digital_banking_transfer_ledger.common.exception.BusinessException;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.dto.CustomerCreateRequest;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.dto.CustomerResponse;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.entity.Customer;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.entity.CustomerStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.repository.CustomerRepository;
import com.qnbeyondplus.digital_banking_transfer_ledger.customer.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void shouldCreateCustomerSuccessfully() {

        CustomerCreateRequest request = new CustomerCreateRequest();
        request.setFullName("Ahmed Ali");
        request.setEmail("ahmed@example.com");
        request.setPhoneNumber("01012345678");
        request.setPassword("Ahmed123!");

        Customer customer = new Customer();
        customer.setFullName("Ahmed Ali");
        customer.setEmail("ahmed@example.com");
        customer.setPhoneNumber("01012345678");
        customer.setPassword("hashed-password");
        customer.setStatus(CustomerStatus.ACTIVE);

        when(customerRepository.existsByEmail(request.getEmail()))
                .thenReturn(false);

        when(customerRepository.existsByPhoneNumber(request.getPhoneNumber()))
                .thenReturn(false);

        when(passwordEncoder.encode(request.getPassword()))
                .thenReturn("hashed-password");

        when(customerRepository.save(any(Customer.class)))
                .thenReturn(customer);

        CustomerResponse response =
                customerService.createCustomer(request);

        assertEquals("Ahmed Ali", response.getFullName());
        assertEquals("ahmed@example.com", response.getEmail());
        assertEquals("01012345678", response.getPhoneNumber());
        assertEquals(CustomerStatus.ACTIVE, response.getStatus());

        verify(customerRepository)
                .existsByEmail(request.getEmail());

        verify(customerRepository)
                .existsByPhoneNumber(request.getPhoneNumber());

        verify(passwordEncoder)
                .encode(request.getPassword());

        verify(customerRepository)
                .save(any(Customer.class));
    }

    @Test
    void shouldRejectDuplicateCustomerEmail() {

        CustomerCreateRequest request = new CustomerCreateRequest();
        request.setFullName("Ahmed Ali");
        request.setEmail("ahmed@example.com");
        request.setPhoneNumber("01012345678");
        request.setPassword("Ahmed123!");

        when(customerRepository.existsByEmail(request.getEmail()))
                .thenReturn(true);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> customerService.createCustomer(request)
        );

        assertEquals(
                "CUSTOMER_EMAIL_ALREADY_EXISTS",
                exception.getCode()
        );

        verify(customerRepository)
                .existsByEmail(request.getEmail());

        verify(customerRepository, never())
                .existsByPhoneNumber(request.getPhoneNumber());

        verify(passwordEncoder, never())
                .encode(any());

        verify(customerRepository, never())
                .save(any(Customer.class));
    }

    @Test
    void shouldRejectDuplicateCustomerPhoneNumber() {

        CustomerCreateRequest request = new CustomerCreateRequest();
        request.setFullName("Ahmed Ali");
        request.setEmail("ahmed@example.com");
        request.setPhoneNumber("01012345678");
        request.setPassword("Ahmed123!");

        when(customerRepository.existsByEmail(request.getEmail()))
                .thenReturn(false);

        when(customerRepository.existsByPhoneNumber(request.getPhoneNumber()))
                .thenReturn(true);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> customerService.createCustomer(request)
        );

        assertEquals(
                "CUSTOMER_PHONE_ALREADY_EXISTS",
                exception.getCode()
        );

        verify(customerRepository)
                .existsByEmail(request.getEmail());

        verify(customerRepository)
                .existsByPhoneNumber(request.getPhoneNumber());

        verify(passwordEncoder, never())
                .encode(any());

        verify(customerRepository, never())
                .save(any(Customer.class));
    }
}