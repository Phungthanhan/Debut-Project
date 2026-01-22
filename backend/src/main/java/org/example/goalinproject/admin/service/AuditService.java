package org.example.goalinproject.admin.service;

import org.example.goalinproject.admin.dto.response.AuditLogResponse;

import java.util.List;
public interface AuditService {
    void saveAuditLog(Long actorUserId, String entityType, Long entityId, String action, Object beforeData, Object afterData);
    List<AuditLogResponse> getAuditLogsByUser(Long userId);
    List<AuditLogResponse> getAllAuditLogs();
}
