package org.example.goalinproject.coachinggroup.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coachinggroup.dto.request.SubmitAttendanceRequest;
import org.example.goalinproject.coachinggroup.dto.response.CoachClassResponse;
import org.example.goalinproject.coachinggroup.dto.response.SessionParticipantResponse;
import org.example.goalinproject.coachinggroup.service.GroupCoachingService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/coach/group-coaching")
@RequiredArgsConstructor
public class CoachGroupCoachingController {

    private final GroupCoachingService groupCoachingService;

    // 15. Lấy danh sách lớp của tôi (Coach My Classes)
    @GetMapping("/my-classes")
    // Không cần PreAuthorize quyền Admin, chỉ cần là User đăng nhập (hoặc Role COACH nếu sếp có)
    public ResponseEntity<List<CoachClassResponse>> getMyClasses(@CurrentUser User coach) {

        List<CoachClassResponse> response = groupCoachingService.getMyClassesForCoach(coach.getId());

        return ResponseEntity.ok(response);
    }

    // 16. Lấy chi tiết buổi học & Học viên (Coach View)
    @GetMapping("/classes/{classId}/schedules/{scheduleId}/participants")
    public ResponseEntity<List<SessionParticipantResponse>> getClassParticipants(
            @PathVariable Long classId,
            @PathVariable Long scheduleId, // Tạm thời chưa dùng scheduleId để lọc attendance cụ thể, nhưng giữ để đúng REST
            @CurrentUser User coach) {

        List<SessionParticipantResponse> participants = groupCoachingService.getClassParticipants(classId, scheduleId, coach.getId());

        return ResponseEntity.ok(participants);
    }

    @PostMapping("/classes/{classId}/schedules/{scheduleId}/attendance")
    public ResponseEntity<ApiResponse<String>> submitAttendance(
            @PathVariable Long classId,
            @PathVariable Long scheduleId, // Map với sessionId trong DB
            @RequestBody SubmitAttendanceRequest request,
            @CurrentUser User coach) {

        // Gọi service xử lý logic
        // scheduleId ở URL chính là sessionId trong bảng group_coaching_sessions
        groupCoachingService.submitAttendance(classId, scheduleId, coach.getId(), request);

        return ResponseEntity.ok(ApiResponse.success("Đã lưu điểm danh thành công!"));
    }
}
