package org.example.goalinproject.user_management.service;

import org.example.goalinproject.user_management.dto.response.AuditLogResponse;
import java.util.List;

public interface AuditService {
    List<AuditLogResponse> getAuditLogsByUser(Long userId);
    List<AuditLogResponse> getAllAuditLogs();
    void logAction(Long manualActorId, String action, String targetEntity, Long entityId, Object oldVal, Object newVal, String ipAddress);
}
