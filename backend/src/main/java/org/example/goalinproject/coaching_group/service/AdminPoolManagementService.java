package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.CreateDraftClassFromPoolRequest;
import org.example.goalinproject.coaching_group.dto.request.MoveStudentRequest;
import org.example.goalinproject.coaching_group.dto.response.PoolHeatmapResponse;
import org.example.goalinproject.coaching_group.dto.response.ScheduleHeatmapResponse;
import org.example.goalinproject.coaching_group.dto.response.StudentInClassResponse;

import java.util.List;

public interface AdminPoolManagementService {
    List<PoolHeatmapResponse> getPoolHeatmap();
    Boolean moveStudent(MoveStudentRequest request);
    List<StudentInClassResponse> getStudentsByHeatmapCell(String tagKey, String timeSlot);
    List<StudentInClassResponse> searchPoolStudents(String keyword, String targetType);
    Boolean createDraftClassFromPool(CreateDraftClassFromPoolRequest request);
    List<StudentInClassResponse> getStudentsBySchedule(String dayOfWeek, String timeSlot);
    List<ScheduleHeatmapResponse> getScheduleHeatmap();
}
