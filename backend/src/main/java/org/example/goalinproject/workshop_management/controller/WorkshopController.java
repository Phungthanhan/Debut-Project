package org.example.goalinproject.workshop_management.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.security.SecurityUtils;
import org.example.goalinproject.common.constant.WorkshopPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.WorkshopProposal;
import org.example.goalinproject.profiles_roles.dto.response.InstructorDashboardResponse;
import org.example.goalinproject.workshop_management.dto.request.WorkshopContentRequest;
import org.example.goalinproject.workshop_management.dto.request.WorkshopProposalRequest;
import org.example.goalinproject.workshop_management.dto.response.WorkshopProposalResponse;
import org.example.goalinproject.workshop_management.service.WorkshopService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/workshops")
@RequiredArgsConstructor
public class WorkshopController {
    private final WorkshopService service;

    // Gửi yêu cầu mở Workshop mới
    @PostMapping("/request")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_CREATE + "')")
    public ApiResponse<WorkshopProposal> requestWorkshop(@Valid @RequestBody WorkshopProposalRequest req) {
        return ApiResponse.<WorkshopProposal>builder()
                .result(service.createProposal(req))
                .build();
    }

    // Soạn/Cập nhật nội dung chi tiết
    @PutMapping("/{workshop_id}/content")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_CREATE + "')")
    public ApiResponse<WorkshopProposal> updateContent(@Valid @PathVariable Long workshop_id,
                                                       @RequestBody WorkshopContentRequest req) {
        return ApiResponse.<WorkshopProposal>builder()
                .result(service.updateContent(workshop_id, req))
                .build();
    }

    @PutMapping("/request/{id}")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_CREATE + "')")
    public ApiResponse<WorkshopProposal> updateProposal(@PathVariable Long id,
                                                        @RequestBody WorkshopProposalRequest req) {
        return ApiResponse.<WorkshopProposal>builder()
                .result(service.updateProposal(id, req))
                .build();
    }

    // Xem danh sách đề xuất của tôi
    @GetMapping("/my-proposals")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_CREATE + "')")
    public ApiResponse<List<WorkshopProposalResponse>> getMyProposals() {
        return ApiResponse.<List<WorkshopProposalResponse>>builder()
                .result(service.getMyProposals())
                .build();
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_CREATE + "')")
    public ApiResponse<WorkshopProposal> submitProposal(@PathVariable Long id) {
        return ApiResponse.<WorkshopProposal>builder()
                .result(service.submitProposal(id))
                .build();
    }

    @PostMapping("/proposals/{id}/confirm-schedule")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_CREATE + "')")
    public ApiResponse<String> confirmSchedule(@PathVariable Long id) {
        service.instructorConfirmSchedule(id);
        return ApiResponse.<String>builder()
                .result("Đã xác nhận lịch dạy thành công!")
                .build();
    }
    @PostMapping("/{id}/operator/accept")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> acceptOperatorRole(@PathVariable Long id) {
        service.handleOperatorDecision(id, true);
        return ApiResponse.<Void>builder().message("Bạn đã CHẤP NHẬN hỗ trợ Workshop này.").build();
    }

    @PostMapping("/{id}/operator/decline")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> declineOperatorRole(@PathVariable Long id) {
        service.handleOperatorDecision(id, false);
        return ApiResponse.<Void>builder().message("Bạn đã TỪ CHỐI hỗ trợ Workshop.").build();
    }
    @GetMapping("/dashboard/stats")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_CREATE + "')")
    public ApiResponse<InstructorDashboardResponse> getDashboardStats() {
        return ApiResponse.<InstructorDashboardResponse>builder()
                .result(service.getInstructorDashboardStats())
                .build();
    }

    @PostMapping("/proposals/{id}/reject-schedule")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_CREATE + "')")
    public ApiResponse<String> rejectSchedule(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        String reason = payload.get("reason");
        if (reason == null || reason.trim().isEmpty()) {
            throw new RuntimeException("Vui lòng cung cấp lý do từ chối!");
        }
        service.instructorRejectSchedule(id, reason);
        return ApiResponse.<String>builder()
                .result("Đã gửi lý do từ chối lịch cho Admin thành công!")
                .build();
    }
}
