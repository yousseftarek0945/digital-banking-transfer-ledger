package com.qnbeyondplus.digital_banking_transfer_ledger;

import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.entity.SystemUser;
import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.repository.SystemUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class DigitalBankingTransferLedgerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DigitalBankingTransferLedgerApplication.class, args);
    }

    @Bean
    CommandLineRunner resetApproverPassword(
            SystemUserRepository systemUserRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            SystemUser approver = systemUserRepository
                    .findByUsername("approver")
                    .orElseThrow(() ->
                            new RuntimeException("Approver user not found"));

            approver.setPassword(
                    passwordEncoder.encode("Qnb@12345")
            );

            systemUserRepository.save(approver);

            System.out.println("========================================");
            System.out.println("APPROVER PASSWORD RESET SUCCESSFULLY");
            System.out.println("Username: approver");
            System.out.println("Password: Qnb@12345");
            System.out.println("========================================");
        };
    }
}