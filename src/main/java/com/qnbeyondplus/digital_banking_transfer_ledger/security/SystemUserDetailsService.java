package com.qnbeyondplus.digital_banking_transfer_ledger.security;

import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.entity.SystemUser;
import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.entity.SystemUserStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.repository.SystemUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class SystemUserDetailsService implements UserDetailsService {

    private final SystemUserRepository systemUserRepository;

    public SystemUserDetailsService(
            SystemUserRepository systemUserRepository
    ) {
        this.systemUserRepository = systemUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        SystemUser systemUser =
                systemUserRepository
                        .findByUsername(username)
                        .orElseThrow(() ->
                                new UsernameNotFoundException(
                                        "System user not found: " + username
                                )
                        );

        boolean active =
                systemUser.getStatus() == SystemUserStatus.ACTIVE;

        return User.builder()
                .username(systemUser.getUsername())
                .password(systemUser.getPassword())
                .roles(systemUser.getRole().name())
                .disabled(!active)
                .build();
    }
}