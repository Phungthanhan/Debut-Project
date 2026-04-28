package org.example.goalinproject.class_service_management.service;

import org.example.goalinproject.class_service_management.dto.request.CreateClassRequest;
import org.example.goalinproject.class_service_management.dto.request.HandlePendingClassRequest;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.entity.ClassEntity;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;

public interface ClassLifecycleService {
    // Đổi kiểu trả về thành ClassEntity
    ClassEntity createDraftClass(CreateClassRequest request);
    ClassEntity publishClass(Long classId);
    Page<ClassEntity> getClasses(String keyword, Long classTypeId, ClassStatus status,
                                 Long instructorId, Long ownerId,
                                 LocalDateTime startDate, LocalDateTime endDate, Integer minStudent, Integer maxStudent,
                                 int page, int limit, String sortStr );
    ClassEntity getClassDetail(Long id);
    ClassEntity updateClass(Long id, CreateClassRequest request);
    ClassEntity cancelClass(Long id, String reason, Boolean isInstructorFault);
    ClassEntity closeClass(Long classId);
    void deleteDraftClass(Long id);
    ClassEntity confirmClass(Long classId);
    void removeStudentFromClass(Long classId, Long studentId);
    ClassEntity updateRegistrationDeadline(Long id, LocalDateTime newDeadline);
    ClassEntity respondToAssignment(Long classId, EOperatorStatus status);
    ClassEntity handlePendingDecision(Long classId, HandlePendingClassRequest request);
    ClassEntity transferClassOwnership(Long classId, Long newOwnerId);
    void updateFeedbackForm(Long classId, Long newFeedbackFormId);
    void resolveWithRefund(Long participationId);
    void resolveWithTransfer(Long participationId, Long newClassId);
    void changeClassOperator(Long classId, Long operatorId);
    ClassEntity completeClass(Long id);
}
