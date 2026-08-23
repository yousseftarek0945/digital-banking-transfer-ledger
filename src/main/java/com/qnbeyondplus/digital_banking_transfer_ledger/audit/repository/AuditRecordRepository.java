package com.qnbeyondplus.digital_banking_transfer_ledger.audit.repository;

import com.qnbeyondplus.digital_banking_transfer_ledger.audit.entity.AuditRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRecordRepository 
        extends JpaRepository<AuditRecord, Long> {

}