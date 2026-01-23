package org.example.goalinproject.user_management.service;

import org.example.goalinproject.user_management.dto.response.AuditLogResponse;

import java.util.List;
public interface AuditService {
    void saveAuditLog(Long actorUserId, String entityType, Long entityId, String action, Object beforeData, Object afterData);
    List<AuditLogResponse> getAuditLogsByUser(Long userId);
    List<AuditLogResponse> getAllAuditLogs();
}
