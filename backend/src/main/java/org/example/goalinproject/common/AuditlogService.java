package org.example.goalinproject.common;

public interface AuditlogService {
    void logAction(Long manualActorId, String action, String targetEntity, Long entityId, Object oldVal, Object newVal);
}
