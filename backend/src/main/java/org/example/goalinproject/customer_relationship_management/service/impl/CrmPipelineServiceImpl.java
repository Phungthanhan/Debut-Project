package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.dto.response.PipelineSimpleResponse;
import org.example.goalinproject.entity.CrmSaleProfile;
import org.example.goalinproject.entity.CrmStage;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.example.goalinproject.repository.CrmPipelineRepository;
import org.example.goalinproject.repository.CrmSaleProfileRepository;
import org.example.goalinproject.repository.CrmStageRepository;
import org.example.goalinproject.customer_relationship_management.dto.request.LeadSearchRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.KanbanBoardResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadListResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmPipelineService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CrmPipelineServiceImpl implements CrmPipelineService {

    private final CrmStageRepository crmStageRepository;
    private final CrmLeadRepository crmLeadRepository;
    private final CrmPipelineRepository crmPipelineRepository;
    private final CrmSaleProfileRepository crmSaleProfileRepository;
    // Giả định bạn đã có repository cho bảng crm_pipelines và crm_stages

    @Override
    @Transactional(readOnly = true)
    public KanbanBoardResponse getKanbanBoard(Long pipelineId, LeadSearchRequest filterRequest) {

        // 1. Lấy tên Pipeline (Sale Nội bộ hoặc CTV)
        String pipelineName = crmPipelineRepository.findById(pipelineId)
                .map(p -> p.getName())
                .orElse("Kanban Board");

        // 2. Lấy danh sách các bước (Stages) thuộc Pipeline này, sắp xếp theo order_index
        List<CrmStage> stages = crmStageRepository.findByPipelineIdOrderByOrderIndexAsc(pipelineId);

        List<KanbanBoardResponse.KanbanColumn> columns = new ArrayList<>();

        // 3. Lặp qua từng cột để nhét dữ liệu vào
        for (CrmStage stage : stages) {

            // Lấy 20 Lead đầu tiên cho cột này (Team Dev sẽ dùng Specification/QueryDSL ở đây)
            Pageable top20 = PageRequest.of(0, 20);
            Page<LeadListResponse> leadsPage = getLeadsForStage(stage.getId(), filterRequest, top20);

            // Tính tổng tiền và tổng số lượng Lead trong cột (Bất chấp phân trang)
            // Ghi chú cho Dev: Cần viết 1 hàm Native Query gom nhóm (SUM, COUNT) trong Repository
            // Vd: SELECT COUNT(id), SUM(expected_revenue) FROM crm_leads WHERE stage_id = ? AND ... (các filter)
            Long totalLeadsCount = crmLeadRepository.countLeadsByStageIdAndFilter(stage.getId(), filterRequest);
            BigDecimal totalRevenue = crmLeadRepository.sumExpectedRevenueByStageIdAndFilter(stage.getId(), filterRequest);

            // Build dữ liệu cho 1 Cột
            KanbanBoardResponse.KanbanColumn column = KanbanBoardResponse.KanbanColumn.builder()
                    .stageId(stage.getId())
                    .stageName(stage.getName())
                    .color(stage.getColor())
                    .isWonStage(stage.getIsWonStage())   // 🌟 THÊM DÒNG NÀY
                    .isLostStage(stage.getIsLostStage())
                    .probability(stage.getProbability())
                    .totalLeadsCount(totalLeadsCount)
                    .totalExpectedRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                    .leads(leadsPage.getContent()) // Chỉ nhét 20 thẻ vào đây
                    .build();

            columns.add(column);
        }

        // 4. Trả về toàn bộ bảng
        return KanbanBoardResponse.builder()
                .pipelineId(pipelineId)
                .pipelineName(pipelineName)
                .columns(columns)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeadListResponse> getLeadsForStage(Long stageId, LeadSearchRequest filterRequest, Pageable pageable) {
        // Gắn cứng stageId vào filterRequest để đảm bảo chỉ lấy Lead của cột này
        filterRequest.setStageId(stageId);

        // Gọi hàm Query phân trang trong Repository (Dùng Specification hoặc JPQL)
        // Lưu ý: Map từ Entity CrmLead sang DTO LeadListResponse
        return crmLeadRepository.searchLeadsDynamic(filterRequest, pageable);
    }

    @Override
    @Transactional
    public void reorderStages(List<Long> orderedStageIds) {
        // Cập nhật lại cột order_index dựa trên vị trí của ID trong mảng truyền lên
        for (int i = 0; i < orderedStageIds.size(); i++) {
            Long stageId = orderedStageIds.get(i);
            CrmStage stage = crmStageRepository.findById(stageId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy Stage ID: " + stageId));

            stage.setOrderIndex(i); // Vị trí mới
            crmStageRepository.save(stage);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PipelineSimpleResponse> getMyPipelines(Long saleId) {
        // 1. Lấy các luồng được phân quyền chính thức
        CrmSaleProfile profile = crmSaleProfileRepository.findByUserId(saleId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Sale Profile"));

        Set<Long> allowedPipelineIds = new java.util.HashSet<>(profile.getAllowedPipelineIds());

        // 2. Lấy thêm các luồng mà Sale đang cầm khách (Dù đã bị tước quyền)
        List<Long> danglingPipelineIds = crmLeadRepository.findDistinctPipelineIdsByAssignedTo(saleId);
        allowedPipelineIds.addAll(danglingPipelineIds);

        // 3. Truy vấn tên Pipeline
        if (allowedPipelineIds.isEmpty()) return java.util.Collections.emptyList();

        return crmPipelineRepository.findByIdsOrdered(allowedPipelineIds).stream()
                .map(p -> PipelineSimpleResponse.builder()
                        .id(p.getId())
                        .name(p.getName())
                        .build())
                .collect(Collectors.toList());
    }
}