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
    public KanbanBoardResponse getKanbanBoard(Long pipelineId, LeadSearchRequest filterRequest, Long currentUserId) {

        // 🌟 CHỐT CHẶN BẢO MẬT: Ép cứng ID của Sale đang đăng nhập vào bộ lọc
        // Bất chấp Frontend có gửi lên cái gì, Backend luôn đè lại bằng currentUserId
        filterRequest.setAssignedTo(currentUserId);

        // 1. Lấy tên Pipeline
        String pipelineName = crmPipelineRepository.findById(pipelineId)
                .map(p -> p.getName())
                .orElse("Kanban Board");

        // 2. Lấy danh sách các bước (Stages)
        List<CrmStage> stages = crmStageRepository.findByPipelineIdOrderByOrderIndexAsc(pipelineId);

        List<KanbanBoardResponse.KanbanColumn> columns = new ArrayList<>();

        // 3. Lặp qua từng cột để nhét dữ liệu vào
        for (CrmStage stage : stages) {

            Pageable top20 = PageRequest.of(0, 20);

            // Vì filterRequest đã bị ép assigneeId = currentUserId ở trên
            // Nên các hàm query dưới đây sẽ tự động chỉ lấy Lead của Sale đó
            Page<LeadListResponse> leadsPage = getLeadsForStage(stage.getId(), filterRequest, top20);
            Long totalLeadsCount = crmLeadRepository.countLeadsByStageIdAndFilter(stage.getId(), filterRequest);
            BigDecimal totalRevenue = crmLeadRepository.sumExpectedRevenueByStageIdAndFilter(stage.getId(), filterRequest);

            // Build dữ liệu cho 1 Cột
            KanbanBoardResponse.KanbanColumn column = KanbanBoardResponse.KanbanColumn.builder()
                    .stageId(stage.getId())
                    .stageName(stage.getName())
                    .color(stage.getColor())
                    .isWonStage(stage.getIsWonStage())
                    .isLostStage(stage.getIsLostStage())
                    .probability(stage.getProbability())
                    .totalLeadsCount(totalLeadsCount)
                    .totalExpectedRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                    .leads(leadsPage.getContent())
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
                .map(p -> {
                    // 🌟 LẤY SỐ LƯỢNG KHÁCH ĐANG CHĂM TRONG PIPELINE NÀY
                    int activeCount = crmLeadRepository.countActiveLeadsForSaleInPipeline(saleId, p.getId());

                    return PipelineSimpleResponse.builder()
                            .id(p.getId())
                            .name(p.getName())
                            .activeLeadsCount(activeCount) // 🌟 GÁN VÀO ĐÂY
                            .build();
                })
                .collect(Collectors.toList());
    }
}