package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.SettingDto.*;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadSourceResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmSettingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/crm/settings")
@RequiredArgsConstructor
public class CrmSettingController {

    private final CrmSettingService settingService;

    // --- 1. CẤU HÌNH PIPELINES ---
    @GetMapping("/pipelines")
    public ApiResponse<List<PipelineDto>> getAllPipelines() {
        return ApiResponse.success(settingService.getAllPipelines());
    }

    @PostMapping("/pipelines")
    public ApiResponse<Long> createPipeline(@RequestBody PipelineDto request) {
        return ApiResponse.created(settingService.createPipeline(request));
    }

    @PutMapping("/pipelines/{id}")
    public ApiResponse<Void> updatePipeline(@PathVariable Long id, @RequestBody PipelineDto request) {
        settingService.updatePipeline(id, request);
        return ApiResponse.success("Cập nhật Pipeline thành công");
    }

    // --- 2. CẤU HÌNH STAGES (BƯỚC BÁN HÀNG) ---
    // Lấy stage theo pipeline cụ thể để render Kanban
    @GetMapping("/pipelines/{pipelineId}/stages")
    public ApiResponse<List<StageDto>> getStagesByPipeline(@PathVariable Long pipelineId) {
        return ApiResponse.success(settingService.getStagesByPipeline(pipelineId));
    }

    @PostMapping("/stages")
    public ApiResponse<Long> createStage(@RequestBody StageDto request) {
        return ApiResponse.created(settingService.createStage(request));
    }

    @PutMapping("/stages/{id}")
    public ApiResponse<Void> updateStage(@PathVariable Long id, @RequestBody StageDto request) {
        settingService.updateStage(id, request);
        return ApiResponse.success("Cập nhật Stage thành công");
    }

    @DeleteMapping("/stages/{id}")
    public ApiResponse<Void> deleteStage(@PathVariable Long id) {
        settingService.deleteStage(id);
        return ApiResponse.success("Xóa Stage thành công");
    }

    // --- 3. CẤU HÌNH LOST REASONS (LÝ DO THẤT BẠI) ---
    @GetMapping("/lost-reasons")
    public ApiResponse<List<LostReasonDto>> getAllLostReasons() {
        return ApiResponse.success(settingService.getAllLostReasons());
    }

    @PostMapping("/lost-reasons")
    public ApiResponse<Long> createLostReason(@RequestBody LostReasonDto request) {
        return ApiResponse.created(settingService.createLostReason(request));
    }

    @PutMapping("/lost-reasons/{id}")
    public ApiResponse<Void> updateLostReason(@PathVariable Long id, @RequestBody LostReasonDto request) {
        settingService.updateLostReason(id, request);
        return ApiResponse.success("Cập nhật Lost Reason thành công");
    }

    @DeleteMapping("/lost-reasons/{id}")
    public ApiResponse<Void> deleteLostReason(@PathVariable Long id) {
        settingService.deleteLostReason(id);
        return ApiResponse.success("Xóa Lost Reason thành công");
    }

    @DeleteMapping("/pipelines/{id}")
    public ApiResponse<Void> deletePipeline(
            @PathVariable Long id,
            @RequestParam Long fallbackPipelineId) { // 🌟 Bắt buộc chọn nơi nhận Lead cũ
        settingService.deletePipelineWithFallback(id, fallbackPipelineId);
        return ApiResponse.success("Đã xóa Pipeline và di dời Lead thành công");
    }

    // Lấy danh sách Nguồn khách hàng (Đang active)
    @GetMapping("/lead-sources")
    public ApiResponse<List<LeadSourceResponse>> getActiveLeadSources() {
        return ApiResponse.success(settingService.getActiveLeadSources());
    }


}