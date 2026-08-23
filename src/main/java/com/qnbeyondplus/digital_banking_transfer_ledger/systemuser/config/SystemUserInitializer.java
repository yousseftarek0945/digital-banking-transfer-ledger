package com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.config;

import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.entity.SystemUser;
import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.entity.SystemUserRole;
import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.entity.SystemUserStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.repository.SystemUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SystemUserInitializer {

    @Bean
    CommandLineRunner initializeSystemUsers(
            SystemUserRepository systemUserRepository,
            PasswordEncoder passwordEncoder
    ) {

        return args -> {

            if (systemUserRepository.findByUsername("customer").isEmpty()) {

                SystemUser customer = new SystemUser();

                customer.setUsername("customer");
                customer.setPassword(
                        passwordEncoder.encode("Password@123")
                );
                customer.setRole(SystemUserRole.CUSTOMER);
                customer.setStatus(SystemUserStatus.ACTIVE);

                systemUserRepository.save(customer);

                System.out.println(
                        "SYSTEM USER CREATED: customer"
                );
            }

            if (systemUserRepository.findByUsername("approver").isEmpty()) {

                SystemUser approver = new SystemUser();

                approver.setUsername("approver");
                approver.setPassword(
                        passwordEncoder.encode("Password@123")
                );
                approver.setRole(SystemUserRole.APPROVER);
                approver.setStatus(SystemUserStatus.ACTIVE);

                systemUserRepository.save(approver);

                System.out.println(
                        "SYSTEM USER CREATED: approver"
                );
            }

            System.out.println(
                    "SYSTEM USERS COUNT: "
                            + systemUserRepository.count()
            );
        };
    }
}