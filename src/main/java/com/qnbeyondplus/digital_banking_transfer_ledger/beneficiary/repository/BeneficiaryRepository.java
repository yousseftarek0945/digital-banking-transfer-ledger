package com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.repository;

import com.qnbeyondplus.digital_banking_transfer_ledger.beneficiary.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

    boolean existsByCustomerIdAndBeneficiaryAccountId(
            Long customerId,
            Long beneficiaryAccountId
    );

    List<Beneficiary> findByCustomerId(Long customerId);
}