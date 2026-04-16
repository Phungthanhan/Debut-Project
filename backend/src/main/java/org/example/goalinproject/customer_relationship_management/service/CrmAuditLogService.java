package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.entity.CrmAuditLog;

public interface CrmAuditLogService {
    void logActionRequiresNew(CrmAuditLog log);
}
