package com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.repository;

import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.entity.SystemUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SystemUserRepository extends JpaRepository<SystemUser, Long> {

    Optional<SystemUser> findByUsername(String username);
}