package com.qnbeyondplus.digital_banking_transfer_ledger.customer.repository;

import com.qnbeyondplus.digital_banking_transfer_ledger.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Customer> findByPhoneNumber(String phoneNumber);

boolean existsByPhoneNumber(String phoneNumber);
}