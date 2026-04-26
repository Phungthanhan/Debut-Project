package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.LeadSearchRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.KanbanBoardResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadListResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.PipelineSimpleResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmPipelineService;
import org.example.goalinproject.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/crm/pipelines")
@RequiredArgsConstructor
public class CrmPipelineController {

    private final CrmPipelineService pipelineService;

    // 1. Tải toàn bộ bảng Kanban lần đầu (kèm bộ lọc)
    @GetMapping("/{pipelineId}/board")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_PIPELINE_VIEW + "')")
    public ApiResponse<KanbanBoardResponse> getKanbanBoard(
            @PathVariable Long pipelineId,
            @ModelAttribute LeadSearchRequest filterRequest,
            @CurrentUser User user // Lấy thông tin User từ Token
    ) {
        // Truyền thẳng ID của sale xuống Service
        KanbanBoardResponse response = pipelineService.getKanbanBoard(pipelineId, filterRequest, user.getId());

        return ApiResponse.success(response);
    }

    // 2. Cuộn tải thêm (Lazy load) thẻ Lead cho 1 cột cụ thể
    // 2. Cuộn tải thêm (Lazy load) thẻ Lead cho 1 cột cụ thể
    @GetMapping("/stages/{stageId}/leads")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_PIPELINE_VIEW + "')")
    public ApiResponse<Page<LeadListResponse>> getLeadsByStage(
            @PathVariable Long stageId,
            @ModelAttribute LeadSearchRequest filterRequest,
            Pageable pageable,
            @CurrentUser User user // 🌟 Lấy user ở đây nữa
    ) {
        // 🌟 FIX BUG 3: Kiểm tra xem User này là Sếp (Manager/Admin) hay Sale quèn
        boolean isManagerOrAdmin = user.getRoles().stream()
                .anyMatch(r -> r.getName().equals("MANAGER") || r.getName().equals("ADMIN"));

        if (!isManagerOrAdmin) {
            // Nếu chỉ là SALE bình thường: Ép cứng để tự bảo vệ, tránh việc họ thay đổi ID trên URL để xem trộm khách của người khác
            filterRequest.setAssignedTo(user.getId());
        }
        // NẾU LÀ SẾP: Không làm gì cả.
        // Truyền thẳng stageId vào filter để đảm bảo SQL chạy đúng Cột đang cuộn
        filterRequest.setStageId(stageId);

        return ApiResponse.success(pipelineService.getLeadsForStage(stageId, filterRequest, pageable));
    }

    // 3. Sắp xếp lại thứ tự các cột (Giữ nguyên)
    @PostMapping("/stages/reorder")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_PIPELINE_MANAGE + "')")
    public ApiResponse<Void> reorderStages(@RequestBody List<Long> orderedStageIds) {
        pipelineService.reorderStages(orderedStageIds);
        return ApiResponse.success("Sắp xếp lại các cột thành công");
    }

    // 4. Lấy danh sách luồng (Giữ nguyên)
    @GetMapping("/my-pipelines")
//    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_PIPELINE_VIEW + "')")
    public ApiResponse<List<PipelineSimpleResponse>> getMyPipelines(@CurrentUser User user) {
        return ApiResponse.success(pipelineService.getMyPipelines(user.getId()));
    }
}