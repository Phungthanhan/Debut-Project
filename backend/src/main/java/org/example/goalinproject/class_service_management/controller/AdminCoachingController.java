package org.example.goalinproject.class_service_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.CoachingCreateRequest;
import org.example.goalinproject.class_service_management.dto.request.CoachingScheduleRequest;
import org.example.goalinproject.class_service_management.dto.request.CoachingSearchRequest;
import org.example.goalinproject.class_service_management.dto.response.CoachingResponse;
import org.example.goalinproject.class_service_management.dto.response.PageResponse;
import org.example.goalinproject.class_service_management.enums.ECoachingStatus;
import org.example.goalinproject.class_service_management.service.CoachingService;
import org.example.goalinproject.common.constant.CoachingPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.CoachingSession;
import org.example.goalinproject.repository.CoachingRepository;
import org.example.goalinproject.repository.CoachingSessionRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/coaching-sessions")
@RequiredArgsConstructor
public class AdminCoachingController {
    private final CoachingService coachingService;
    private final CoachingSessionRepository coachingRepo;

    @GetMapping
    @PreAuthorize("hasAuthority('" + CoachingPermissions.COACHING_VIEW + "')")
    public ApiResponse<PageResponse<CoachingResponse>> getAllSessions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "5") Integer size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priceRange,
            @RequestParam(required = false) String dateRange,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long instructorId,
            @RequestParam(required = false) Long operatorId,
            @RequestParam(defaultValue = "createdAt,desc") String sort
    ) {
        // Xử lý các chuỗi rỗng thành null an toàn
        search = (search != null && search.trim().isEmpty()) ? null : search;
        status = (status != null && status.trim().isEmpty()) ? null : status;
        priceRange = (priceRange != null && priceRange.trim().isEmpty()) ? null : priceRange;

        List<String> dateList = null;
        if (dateRange != null && !dateRange.trim().isEmpty()) {
            dateList = List.of(dateRange.split(","));
        }

        return ApiResponse.<PageResponse<CoachingResponse>>builder()
                .result(coachingService.getAllSessions(
                        page, size, search, status, priceRange, dateList,
                        studentId, instructorId, operatorId, sort
                ))
                .build();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('" + CoachingPermissions.COACHING_CREATE + "')")
    public ApiResponse<CoachingResponse> createSession(@RequestBody CoachingCreateRequest request) {
        return ApiResponse.<CoachingResponse>builder()
                .result(coachingService.createSession(request))
                .build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CoachingPermissions.COACHING_VIEW + "')")
    public ApiResponse<CoachingResponse> getSessionDetail(@PathVariable Long id) {
        return ApiResponse.<CoachingResponse>builder()
                .result(coachingService.getSessionDetail(id))
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CoachingPermissions.COACHING_UPDATE + "')")
    public ApiResponse<CoachingResponse> updateSession(@PathVariable Long id, @RequestBody CoachingCreateRequest request) {
        return ApiResponse.<CoachingResponse>builder()
                .result(coachingService.updateSession(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CoachingPermissions.COACHING_DELETE + "')")
    public ApiResponse<Void> deleteSession(@PathVariable Long id) {
        coachingService.deleteSession(id);
        return ApiResponse.<Void>builder().message("Đã xóa phiên coaching").build();
    }

    @PostMapping("/{id}/schedule")
    @PreAuthorize("hasAuthority('" + CoachingPermissions.COACHING_MANAGE_SCHEDULE + "')")
    public ApiResponse<CoachingResponse> scheduleSession(@PathVariable Long id, @RequestBody CoachingScheduleRequest request) {
        return ApiResponse.<CoachingResponse>builder()
                .result(coachingService.scheduleSession(id, request))
                .build();
    }

    @PutMapping("/{id}/schedule")
    @PreAuthorize("hasAuthority('" + CoachingPermissions.COACHING_MANAGE_SCHEDULE + "')")
    public ApiResponse<CoachingResponse> updateSchedule(@PathVariable Long id, @RequestBody CoachingScheduleRequest request) {
        return ApiResponse.<CoachingResponse>builder()
                .result(coachingService.scheduleSession(id, request))
                .build();
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAuthority('" + CoachingPermissions.COACHING_MANAGE_SCHEDULE + "')")
    public ApiResponse<Void> confirmSession(@PathVariable Long id) {
        coachingService.changeStatus(id, ECoachingStatus.CONFIRMED);
        return ApiResponse.<Void>builder().message("Đã xác nhận lịch").build();
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('" + CoachingPermissions.COACHING_MANAGE_SCHEDULE + "')")
    public ApiResponse<Void> cancelSession(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String reason = body.get("reason");
        if (reason == null || reason.trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập lý do hủy");
        }
        coachingService.cancelSession(id, reason);
        return ApiResponse.<Void>builder().message("Đã hủy lịch thành công").build();
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAuthority('" + CoachingPermissions.COACHING_MANAGE_SCHEDULE + "')")
    public ApiResponse<Void> completeSession(@PathVariable Long id) {
        coachingService.changeStatus(id, ECoachingStatus.COMPLETED);
        return ApiResponse.<Void>builder().message("Đã hoàn thành phiên coaching").build();
    }

    @PostMapping("/{id}/operator/accept")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> acceptOperatorRole(@PathVariable Long id) {
        coachingService.handleOperatorDecision(id, true);
        return ApiResponse.<Void>builder().message("Bạn đã CHẤP NHẬN trở thành Trợ giảng cho lớp này.").build();
    }

    @PostMapping("/{id}/operator/decline")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> declineOperatorRole(@PathVariable Long id) {
        coachingService.handleOperatorDecision(id, false);
        return ApiResponse.<Void>builder().message("Bạn đã TỪ CHỐI phân công Trợ giảng.").build();
    }

    @PatchMapping("/{id}/cohost-status")
    public ApiResponse<Void> updateCohostStatus(@PathVariable Long id, @RequestParam Boolean status) {
        CoachingSession session = coachingRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy session"));

        session.setIsCohostGranted(status);
        coachingRepo.save(session);

        return ApiResponse.<Void>builder().message("Cập nhật trạng thái thành công").build();
    }
}
