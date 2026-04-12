package org.example.goalinproject.class_service_management.service;

import java.time.LocalDateTime;

public interface ScheduleValidationService {
    void validateUserAvailability(Long userId, LocalDateTime newStart, LocalDateTime newEnd, String roleName, Long excludeSessionId,Long excludeClassId);
}
