package org.example.goalinproject.operating.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.OperatingPermissions; // [IMPORT QUAN TRỌNG]
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.operating.dto.request.*;
import org.example.goalinproject.operating.dto.response.*;
import org.example.goalinproject.operating.service.OperatingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize; // [IMPORT QUAN TRỌNG]
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("admin/schedules")
@RequiredArgsConstructor
public class    OperatingController {

    private final OperatingService operatingService;

    // 1. Lấy danh sách lịch trực
    @GetMapping("/mine")
    @PreAuthorize("hasAuthority('" + OperatingPermissions.OPERATING_ACTION_EXECUTE + "')")
    public ApiResponse<List<MyScheduleResponse>> getMySchedules(
            @RequestParam(name = "from_date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(name = "to_date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) String keyword,
            @RequestParam String status,
            @CurrentUser User user
    ) {
        List<MyScheduleResponse> result = operatingService.getMySchedules(user.getId(), fromDate, toDate, status, keyword);

        return ApiResponse.<List<MyScheduleResponse>>builder()
                .code(1000)
                .message("Lấy danh sách lịch trực thành công")
                .result(result)
                .build();
    }

    // 2. Handshake (Nhận/Từ chối lớp Class/Slot lẻ)
    @PutMapping("/{id}/operator-status")
    @PreAuthorize("hasAuthority('" + OperatingPermissions.OPERATING_ACTION_EXECUTE + "')")
    public ApiResponse<Void> updateOperatorStatus(
            @PathVariable Long id,
            @RequestParam String type,
            @RequestBody UpdateOperatorStatusRequest request,
            @CurrentUser User user
    ) {
        operatingService.updateOperatorStatus(id, type, request.getStatus(), user.getId());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã cập nhật trạng thái nhận lớp thành công.")
                .build();
    }

    // 3. Xem chi tiết lớp
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + OperatingPermissions.OPERATING_ACTION_EXECUTE + "')")
    public ApiResponse<ScheduleDetailResponse> getScheduleDetail(
            @PathVariable Long id,
            @RequestParam String type
    ) {
        ScheduleDetailResponse result = operatingService.getScheduleDetail(id, type);

        return ApiResponse.<ScheduleDetailResponse>builder()
                .code(1000)
                .message("Lấy thông tin chi tiết lớp thành công")
                .result(result)
                .build();
    }

    // 4. Lấy danh sách điểm danh
    @GetMapping("/{id}/participants")
    @PreAuthorize("hasAuthority('" + OperatingPermissions.OPERATING_ACTION_EXECUTE + "')")
    public ApiResponse<List<AttendanceParticipantResponse>> getAttendanceParticipants(
            @PathVariable Long id,
            @RequestParam String type
    ) {
        List<AttendanceParticipantResponse> result = operatingService.getAttendanceParticipants(id, type);

        return ApiResponse.<List<AttendanceParticipantResponse>>builder()
                .code(1000)
                .message("Lấy danh sách điểm danh thành công")
                .result(result)
                .build();
    }

    // 5. Điểm danh hàng loạt
    @PutMapping("/{id}/attendance")
    @PreAuthorize("hasAuthority('" + OperatingPermissions.OPERATING_ACTION_EXECUTE + "')")
    public ApiResponse<String> submitBulkAttendance(
            @PathVariable Long id,
            @RequestParam String type,
            @RequestBody List<AttendanceUpdateRequest> request,
            @CurrentUser User user // [UPDATE] Inject User
    ) {
        operatingService.submitBulkAttendance(id, type, request, user.getId());

        return ApiResponse.<String>builder()
                .code(1000)
                .message("Đã cập nhật điểm danh thành công cho " + request.size() + " học viên.")
                .build();
    }

    // 6. Cập nhật Link Meet
    @PutMapping("/{id}/meeting-link")
    @PreAuthorize("hasAuthority('" + OperatingPermissions.OPERATING_ACTION_EXECUTE + "')")
    public ApiResponse<Void> updateMeetingLink(
            @PathVariable Long id,
            @RequestParam String type,
            @RequestBody UpdateMeetingLinkRequest request,
            @CurrentUser User user
    ) {
        operatingService.updateMeetingLink(id, type, request.getLink(), user.getId());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã cập nhật link phòng học thành công.")
                .build();
    }

    // 7. Báo cáo sự cố
    @PostMapping("/{id}/incidents")
    @PreAuthorize("hasAuthority('" + OperatingPermissions.OPERATING_ACTION_EXECUTE + "')")
    public ApiResponse<Void> reportIncident(
            @PathVariable Long id,
            @RequestParam String type,
            @RequestBody CreateIncidentRequest request,
            @CurrentUser User user
    ) {
        operatingService.reportIncident(id, type, request, user.getId());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã ghi nhận sự cố thành công.")
                .build();
    }

    // 8. Cập nhật Link Record
    @PutMapping("/{id}/recording")
    @PreAuthorize("hasAuthority('" + OperatingPermissions.OPERATING_ACTION_EXECUTE + "')")
    public ApiResponse<Void> updateRecordingUrl(
            @PathVariable Long id,
            @RequestParam String type,
            @RequestBody UpdateRecordingRequest request,
            @CurrentUser User user
    ) {
        operatingService.updateRecordingUrl(id, type, request.getRecordingUrl(), user.getId());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã cập nhật link record thành công.")
                .build();
    }

    // 9. Lấy nội dung Recap
    @GetMapping("/{id}/recap")
    @PreAuthorize("hasAuthority('" + OperatingPermissions.OPERATING_ACTION_EXECUTE + "')")
    public ApiResponse<RecapResponse> getRecap(
            @PathVariable Long id,
            @RequestParam String type
    ) {
        RecapResponse result = operatingService.getRecapContent(id, type);

        return ApiResponse.<RecapResponse>builder()
                .code(1000)
                .message("Lấy nội dung tổng kết thành công")
                .result(result)
                .build();
    }

    // 10. Lưu nháp Recap
    @PutMapping("/{id}/recap")
    @PreAuthorize("hasAuthority('" + OperatingPermissions.OPERATING_ACTION_EXECUTE + "')")
    public ApiResponse<Void> saveRecapDraft(
            @PathVariable Long id,
            @RequestParam String type,
            @RequestBody SaveRecapRequest request,
            @CurrentUser User user
    ) {
        operatingService.saveRecapDraft(id, type, request, user.getId());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã lưu nháp nội dung tổng kết.")
                .build();
    }

    // 11. Gửi Recap (Publish)
    @PostMapping("/{id}/recap/send")
    @PreAuthorize("hasAuthority('" + OperatingPermissions.OPERATING_ACTION_EXECUTE + "')")
    public ApiResponse<PublishRecapResponse> publishRecap(
            @PathVariable Long id,
            @RequestParam String type,
            @RequestBody(required = false) PublishRecapRequest request,
            @CurrentUser User user
    ) {
        if (request == null) {
            request = new PublishRecapRequest();
        }

        PublishRecapResponse result = operatingService.publishRecap(id, type, request, user.getId());

        return ApiResponse.<PublishRecapResponse>builder()
                .code(1000)
                .message("Thao tác thành công")
                .result(result)
                .build();
    }

    // 12. Nhận lớp Coaching (Handshake Session)
    @PutMapping("/coaching-sessions/{sessionId}/accept")
    @PreAuthorize("hasAuthority('" + OperatingPermissions.OPERATING_ACTION_EXECUTE + "')")
    public ApiResponse<AcceptSessionResponse> acceptCoachingSession(
            @PathVariable Long sessionId,
            @CurrentUser User user
    ) {
        AcceptSessionResponse result = operatingService.acceptCoachingSession(sessionId, user.getId());

        return ApiResponse.<AcceptSessionResponse>builder()
                .code(1000)
                .message("Thao tác thành công")
                .result(result)
                .build();
    }

    @PutMapping("/coaching-sessions/{sessionId}/reject")
    @PreAuthorize("hasAuthority('" + OperatingPermissions.OPERATING_ACTION_EXECUTE + "')")
    public ApiResponse<Void> rejectCoachingSession(
            @PathVariable Long sessionId,
            @RequestBody UpdateOperatorStatusRequest request, // Dùng lại DTO này để lấy 'reason'
            @CurrentUser User user
    ) {
        // Gọi service xử lý
        operatingService.rejectCoachingSession(sessionId, user.getId(), request.getReason());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã từ chối session thành công")
                .build();
    }



    @GetMapping("/{id}/incidents")
    @PreAuthorize("hasAuthority('" + OperatingPermissions.OPERATING_ACTION_EXECUTE + "')")
    public ApiResponse<List<IncidentResponse>> getIncidents(
            @PathVariable Long id,
            @RequestParam String type
    ) {
        return ApiResponse.<List<IncidentResponse>>builder()
                .code(1000)
                .result(operatingService.getIncidents(id, type))
                .build();
    }

    // Thêm API tạo link tự động
    @PostMapping("/{id}/meeting-link/generate")
    @PreAuthorize("hasAuthority('OPERATING_ACTION_EXECUTE')")
    public ApiResponse<String> generateMeetingLink(
            @PathVariable Long id,
            @RequestParam String type,
            @CurrentUser User user
    ) {
        // Gọi xuống service để xử lý
        String link = operatingService.generateMeetingLink(id, type, user.getId());
        return ApiResponse.success(link);
    }
}