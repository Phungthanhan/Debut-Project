package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.CreateDraftClassFromPoolRequest;
import org.example.goalinproject.coaching_group.dto.request.CreateEmptyDraftRequest;
import org.example.goalinproject.coaching_group.dto.request.MoveStudentRequest;
import org.example.goalinproject.coaching_group.dto.response.PoolHeatmapResponse;
import org.example.goalinproject.coaching_group.dto.response.ScheduleHeatmapResponse;
import org.example.goalinproject.coaching_group.dto.response.StudentInClassResponse;

import java.util.List;

public interface AdminPoolManagementService {
    List<ScheduleHeatmapResponse> getKickoffHeatmap(Long pathwayId);
    Boolean moveStudent(MoveStudentRequest request);
    List<StudentInClassResponse> getStudentsByHeatmapCell(String tagKey, String pathwayName, Integer sessionIndex);
    List<StudentInClassResponse> searchPoolStudents(String keyword, String targetType);
    Boolean createDraftClassFromPool(CreateDraftClassFromPoolRequest request);
    List<StudentInClassResponse> getStudentsBySchedule(String dayOfWeek, String timeSlot, Long pathwayId);
    List<PoolHeatmapResponse> getDeepDiveHeatmap();
    List<ScheduleHeatmapResponse> getScheduleHeatmap();
    Boolean returnStudentToPool(Long studentId, Long classId);
    Boolean deleteDraftClass(Long classId);
    Boolean createEmptyDraft(CreateEmptyDraftRequest request);
}
