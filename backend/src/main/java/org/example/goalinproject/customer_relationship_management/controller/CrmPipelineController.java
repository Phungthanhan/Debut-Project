package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.LeadSearchRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.KanbanBoardResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadListResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.PipelineSimpleResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmPipelineService;
import org.example.goalinproject.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/crm/pipelines")
@RequiredArgsConstructor
public class CrmPipelineController {

    private final CrmPipelineService pipelineService;

    // 1. Tải toàn bộ bảng Kanban lần đầu (kèm bộ lọc)
    @GetMapping("/{pipelineId}/board")
    public ApiResponse<KanbanBoardResponse> getKanbanBoard(
            @PathVariable Long pipelineId,
            @ModelAttribute LeadSearchRequest filterRequest) {
        return ApiResponse.success(pipelineService.getKanbanBoard(pipelineId, filterRequest));
    }

    // 2. Cuộn tải thêm (Lazy load) thẻ Lead cho 1 cột cụ thể
    @GetMapping("/stages/{stageId}/leads")
    public ApiResponse<Page<LeadListResponse>> getLeadsByStage(
            @PathVariable Long stageId,
            @ModelAttribute LeadSearchRequest filterRequest,
            Pageable pageable) {
        return ApiResponse.success(pipelineService.getLeadsForStage(stageId, filterRequest, pageable));
    }

    // 3. Sắp xếp lại thứ tự các cột
    @PostMapping("/stages/reorder")
    public ApiResponse<Void> reorderStages(@RequestBody List<Long> orderedStageIds) {
        pipelineService.reorderStages(orderedStageIds);
        return ApiResponse.success("Sắp xếp lại các cột thành công");
    }

    @GetMapping("/my-pipelines")
    public ApiResponse<List<PipelineSimpleResponse>> getMyPipelines(@CurrentUser User user) {
        return ApiResponse.success(pipelineService.getMyPipelines(user.getId()));
    }
}