package org.example.goalinproject.teaching_management.service;

import org.example.goalinproject.class_service_management.dto.response.PageResponse;
import org.example.goalinproject.entity.CoachingSession;
import org.example.goalinproject.entity.Notification;
import org.example.goalinproject.teaching_management.dto.request.AvailabilityRequest;
import org.example.goalinproject.teaching_management.dto.request.CancelClassRequest;
import org.example.goalinproject.teaching_management.dto.request.ConfirmClassRequest;

import java.time.LocalDateTime;
import java.util.List;

public interface InstructorService {
    void registerAvailability(AvailabilityRequest req);
    List<CoachingSession> getMyCalendar(LocalDateTime start, LocalDateTime end);
    void confirmAssignment(ConfirmClassRequest req);
    void requestCancel(CancelClassRequest req);
    PageResponse<Notification> getMyNotifications(int page, int size);
    boolean isInstructorAvailable(Long instructorProfileId, LocalDateTime start, LocalDateTime end);
}
