package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.OpenClassRequest;
import org.example.goalinproject.coaching_group.dto.response.*;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.CoachingGroupActivityLog;

import java.time.LocalDateTime;
import java.util.List;

public interface AdminClassManagementService {
    OpenClassResponse openClass(OpenClassRequest request, Long adminId);
    OpenClassResponse approveDraftClass(Long classId, Long coachId, LocalDateTime timeSlot);
    List<CoachingClassAdminResponse> getClassesByStatus(String statusStr);
    List<StudentInClassResponse> getStudentsByClassId(Long classId);
    Boolean cancelClassAndReleaseStudents(Long classId);
    Boolean updateClassInfo(Long classId, OpenClassRequest request, Long adminId);
    Boolean removeStudentAndReturnToPool(Long classId, Long userId, Long adminId);
    Boolean addStudentToClass(Long classId, Long userId);
    List<StudentInClassResponse> getAvailableStudentsForClass(Long classId);
    List<CoachingGroupActivityLog> getClassActivityLogs(Long classId);
    // Tìm kiếm nhân viên vận hành (Operator)
    List<OperatorResponse> searchCoachingOperators(String keyword, int page, int limit);
    // Lấy thống kê
    ClassStatisticsResponse getClassStatistics();

}
