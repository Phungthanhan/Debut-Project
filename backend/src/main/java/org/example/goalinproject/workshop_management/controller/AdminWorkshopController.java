package org.example.goalinproject.workshop_management.controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.WorkshopPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.WorkshopProposal;
import org.example.goalinproject.workshop_management.dto.request.WorkshopClassUpdateRequest;
import org.example.goalinproject.workshop_management.dto.request.WorkshopRuleRequest;
import org.example.goalinproject.workshop_management.dto.response.WorkshopProposalResponse;
import org.example.goalinproject.workshop_management.dto.response.WorkshopResponse;
import org.example.goalinproject.workshop_management.service.WorkshopService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminWorkshopController {
    private final WorkshopService service;

    // --- QUẢN LÝ ĐỀ XUẤT ---

    @GetMapping("/workshop-proposals")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_VIEW + "')")
    public ApiResponse<List<WorkshopProposalResponse>> getAllProposals() {
        return ApiResponse.<List<WorkshopProposalResponse>>builder()
                .result(service.getAllProposals())
                .build();
    }

    @GetMapping("/workshop-proposals/{id}")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_VIEW + "')")
    public ApiResponse<WorkshopProposal> getProposalDetail(@PathVariable Long id) {
        return ApiResponse.<WorkshopProposal>builder()
                .result(service.getProposalDetail(id))
                .build();
    }

    @PostMapping("/workshop-proposals/{id}/approve")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_MANAGE + "')")
    public ApiResponse<WorkshopProposal> approveProposal(@PathVariable Long id) {
        return ApiResponse.<WorkshopProposal>builder()
                .result(service.approveProposal(id))
                .build();
    }

    @PostMapping("/workshop-proposals/{id}/reject")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_MANAGE + "')")
    public ApiResponse<WorkshopProposal> rejectProposal(@PathVariable Long id, String reason) {
        return ApiResponse.<WorkshopProposal>builder()
                .result(service.rejectProposal(id, reason))
                .build();
    }

    // --- QUẢN LÝ WORKSHOP (LỚP HỌC) ---

    @GetMapping("/workshops")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_VIEW + "')")
    public ApiResponse<List<WorkshopResponse>> getAllWorkshops() {
        return ApiResponse.<List<WorkshopResponse>>builder()
                .result(service.getAllWorkshops())
                .build();
    }

    @GetMapping("/workshops/{id}")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_VIEW + "')")
    public ApiResponse<WorkshopResponse> getWorkshopDetail(@PathVariable Long id) {
        return ApiResponse.<WorkshopResponse>builder()
                .result(service.getWorkshopDetailDTO(id))
                .build();
    }

    @PutMapping("/workshops/{id}")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_MANAGE + "')")
    public ApiResponse<ClassEntity> updateWorkshopInfo(@PathVariable Long id,
                                                       @RequestBody WorkshopClassUpdateRequest req) {
        return ApiResponse.<ClassEntity>builder()
                .result(service.updateWorkshopInfo(id, req))
                .build();
    }

    @PatchMapping("/workshops/{id}/rules")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_MANAGE + "')")
    public ApiResponse<ClassEntity> updateRules(@PathVariable Long id,
                                                @RequestBody WorkshopRuleRequest req) {
        return ApiResponse.<ClassEntity>builder()
                .result(service.updateRules(id, req))
                .build();
    }

    @PostMapping("/workshops/{id}/publish")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_MANAGE + "')")
    public ApiResponse<ClassEntity> publishWorkshop(@PathVariable Long id) {
        return ApiResponse.<ClassEntity>builder()
                .result(service.publishWorkshop(id))
                .build();
    }

    @PostMapping("/workshops/{id}/cancel")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_MANAGE + "')")
    public ApiResponse<ClassEntity> cancelWorkshop(@PathVariable Long id, String reason) {
        return ApiResponse.<ClassEntity>builder()
                .result(service.cancelWorkshop(id,reason))
                .build();
    }

    @GetMapping("/workshops/{id}/registrations/export")
    @PreAuthorize("hasAuthority('" + WorkshopPermissions.WORKSHOP_VIEW + "')")
    public void exportRegistrations(@PathVariable Long id, HttpServletResponse response) throws IOException {
        service.exportRegistrations(id, response);
    }
}
