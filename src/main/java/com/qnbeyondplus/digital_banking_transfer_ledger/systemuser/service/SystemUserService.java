package com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.service;

import com.qnbeyondplus.digital_banking_transfer_ledger.common.exception.BusinessException;
import com.qnbeyondplus.digital_banking_transfer_ledger.common.exception.ResourceNotFoundException;
import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.entity.SystemUser;
import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.entity.SystemUserRole;
import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.entity.SystemUserStatus;
import com.qnbeyondplus.digital_banking_transfer_ledger.systemuser.repository.SystemUserRepository;
import org.springframework.stereotype.Service;

@Service
public class SystemUserService {

    private final SystemUserRepository systemUserRepository;

    public SystemUserService(SystemUserRepository systemUserRepository) {
        this.systemUserRepository = systemUserRepository;
    }

    public SystemUser getUserById(Long userId) {

        return systemUserRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "System user not found"
                        )
                );
    }

    public SystemUser getActiveUser(Long userId) {

        SystemUser user = getUserById(userId);

        if (user.getStatus() != SystemUserStatus.ACTIVE) {
            throw new BusinessException(
                    "USER_NOT_ACTIVE",
                    "System user is not active"
            );
        }

        return user;
    }

    public SystemUser getActiveApprover(Long userId) {

        SystemUser user = getActiveUser(userId);

        if (user.getRole() != SystemUserRole.APPROVER) {
            throw new BusinessException(
                    "APPROVER_ROLE_REQUIRED",
                    "User is not authorized to approve or reject transfers"
            );
        }

        return user;
    }
}