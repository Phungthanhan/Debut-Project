package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.request.LeadSearchRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.KanbanBoardResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadListResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.PipelineSimpleResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CrmPipelineService {

    // 1. Lấy toàn bộ dữ liệu bảng Kanban (Cột + 20 thẻ đầu tiên mỗi cột)
    KanbanBoardResponse getKanbanBoard(Long pipelineId, LeadSearchRequest filterRequest, Long id);

    // 2. Tải thêm thẻ Lead cho một cột khi user cuộn chuột (Lazy Load)
    Page<LeadListResponse> getLeadsForStage(Long stageId, LeadSearchRequest filterRequest, Pageable pageable);

    // 3. Cập nhật thứ tự các cột
    void reorderStages(List<Long> orderedStageIds);

    List<PipelineSimpleResponse> getMyPipelines(Long saleId);
}
