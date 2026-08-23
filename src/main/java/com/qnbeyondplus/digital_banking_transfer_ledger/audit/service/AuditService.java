package com.qnbeyondplus.digital_banking_transfer_ledger.audit.service;

import com.qnbeyondplus.digital_banking_transfer_ledger.audit.entity.AuditRecord;
import com.qnbeyondplus.digital_banking_transfer_ledger.audit.repository.AuditRecordRepository;

import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditRecordRepository auditRepository;

    public AuditService(
            AuditRecordRepository auditRepository
    ) {
        this.auditRepository = auditRepository;
    }

    public void log(
            String action,
            String entityType,
            long entityId,
            String performedBy,
            String oldStatus,
            String newStatus
    ) {
        AuditRecord record = new AuditRecord();

        record.setAction(action);
        record.setEntityType(entityType);
        record.setEntityId(String.valueOf(entityId));
        record.setPerformedBy(performedBy);
        record.setOldStatus(oldStatus);
        record.setNewStatus(newStatus);

        auditRepository.save(record);
    }
}