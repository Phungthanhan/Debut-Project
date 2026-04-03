package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadSourceResponse;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.customer_relationship_management.dto.SettingDto.*;
import org.example.goalinproject.customer_relationship_management.service.CrmSettingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CrmSettingServiceImpl implements CrmSettingService {

    private final CrmPipelineRepository pipelineRepository;
    private final CrmStageRepository stageRepository;
    private final CrmLostReasonRepository lostReasonRepository;
    private final CrmLeadRepository crmLeadRepository;
    private final CrmLeadSourceRepository crmLeadSourceRepository;
    private final CrmSaleProfileRepository crmSaleProfileRepository;
    private final CrmAuditLogRepository crmAuditLogRepository;


    // ================= PIPELINE =================
    // ================= PIPELINE =================
    @Override
    public List<PipelineDto> getAllPipelines() {
        return pipelineRepository.findAll().stream().map(p -> PipelineDto.builder()
                .id(p.getId())
                .name(p.getName())
                .isActive(p.getIsActive() != null ? p.getIsActive() : true) // 🌟 MAP IS_ACTIVE LÊN FRONTEND
                .build()).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Long createPipeline(PipelineDto request) {
        CrmPipeline pipeline = CrmPipeline.builder()
                .name(request.getName())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true) // 🌟 LƯU IS_ACTIVE
                .build();
        return pipelineRepository.save(pipeline).getId();
    }

    @Override
    @Transactional
    public void updatePipeline(Long id, PipelineDto request) {
        CrmPipeline pipeline = pipelineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Pipeline"));
        pipeline.setName(request.getName());
        if (request.getIsActive() != null) {
            pipeline.setIsActive(request.getIsActive()); // 🌟 LƯU IS_ACTIVE
        }
        pipelineRepository.save(pipeline);
    }

    @Override
    @Transactional
    public void deletePipeline(Long id) {
        // Lưu ý: Trong thực tế nên check xem có Lead nào đang dùng Pipeline này không trước khi xóa
        pipelineRepository.deleteById(id);
    }

    // ================= STAGE =================
    @Override
    public List<StageDto> getStagesByPipeline(Long pipelineId) {
        return stageRepository.findByPipelineIdOrderByOrderIndexAsc(pipelineId).stream().map(s -> StageDto.builder()
                .id(s.getId())
                .pipelineId(s.getPipelineId())
                .name(s.getName())
                .color(s.getColor())
                .orderIndex(s.getOrderIndex())
                .probability(s.getProbability())
                .isWonStage(s.getIsWonStage())
                .isLostStage(s.getIsLostStage())
                .build()).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Long createStage(StageDto request) {
        CrmStage stage = CrmStage.builder()
                .pipelineId(request.getPipelineId())
                .name(request.getName())
                .color(request.getColor())
                .orderIndex(request.getOrderIndex())
                .probability(request.getProbability())
                .isWonStage(request.getIsWonStage() != null ? request.getIsWonStage() : false) // 🌟 LƯU CỜ
                .isLostStage(request.getIsLostStage() != null ? request.getIsLostStage() : false) // 🌟 LƯU CỜ
                .build();
        return stageRepository.save(stage).getId();
    }

    @Override
    @Transactional
    public void updateStage(Long id, StageDto request) {
        CrmStage stage = stageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Stage"));
        stage.setName(request.getName());
        stage.setColor(request.getColor());
        stage.setOrderIndex(request.getOrderIndex());
        stage.setProbability(request.getProbability());

        if (request.getIsWonStage() != null) stage.setIsWonStage(request.getIsWonStage()); // 🌟 LƯU CỜ
        if (request.getIsLostStage() != null) stage.setIsLostStage(request.getIsLostStage()); // 🌟 LƯU CỜ

        stageRepository.save(stage);
    }

    @Override
    @Transactional
    public void deleteStage(Long id) {
        // Cần check kỹ không cho xóa cột nếu đang có Lead nằm trong đó
        stageRepository.deleteById(id);
    }

    // ================= LOST REASON =================
    // ================= LOST REASON (Cập nhật theo Entity của bạn) =================
    @Override
    @Transactional(readOnly = true)
    public List<LostReasonDto> getAllLostReasons() {
        return lostReasonRepository.findAll().stream().map(lr -> LostReasonDto.builder()
                .id(lr.getId())
                .name(lr.getReasonText()) // Map reasonText vào field name của DTO
                .isActive(lr.getIsActive())
                .build()).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Long createLostReason(LostReasonDto request) {
        CrmLostReason reason = CrmLostReason.builder()
                .reasonText(request.getName()) // Lấy từ DTO name lưu vào reasonText
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
        return lostReasonRepository.save(reason).getId();
    }

    @Override
    @Transactional
    public void updateLostReason(Long id, LostReasonDto request) {
        CrmLostReason reason = lostReasonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lý do thất bại"));

        reason.setReasonText(request.getName());
        if (request.getIsActive() != null) {
            reason.setIsActive(request.getIsActive());
        }

        lostReasonRepository.save(reason);
    }

    @Override
    @Transactional
    public void deleteLostReason(Long id) {
        lostReasonRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deletePipelineWithFallback(Long pipelineId, Long fallbackPipelineId) {
        if (pipelineId.equals(fallbackPipelineId)) {
            throw new RuntimeException("Pipeline nhận nuôi không được trùng với Pipeline bị xóa.");
        }

        // 1. Tìm cột đầu tiên của Pipeline nhận nuôi
        Long fallbackStageId = stageRepository.findFirstByPipelineIdOrderByOrderIndexAsc(fallbackPipelineId)
                .map(CrmStage::getId)
                .orElseThrow(() -> new RuntimeException("Pipeline nhận nuôi không hợp lệ."));

        // 2. Di dời toàn bộ Lead "đang tiến hành" sang luồng mới
        crmLeadRepository.migrateActiveLeads(pipelineId, fallbackPipelineId, fallbackStageId);

        // 3. Đánh dấu hoặc ẩn các Lead đã WON/LOST của Pipeline cũ (Tùy bạn chọn)
        // Thông thường nên giữ nguyên pipeline_id để báo cáo cũ không bị sai lệch,
        // nhưng nếu muốn xóa sạch Pipeline khỏi DB thì phải chuyển hết.

        // 4. Xóa các Stage cũ và Pipeline cũ
        stageRepository.deleteByPipelineId(pipelineId);
        pipelineRepository.deleteById(pipelineId);
    }

    @Override
    public List<LeadSourceResponse> getActiveLeadSources() {
        return crmLeadSourceRepository.findByIsActiveTrueOrderByNameAsc()
                .stream()
                .map(source -> LeadSourceResponse.builder()
                        .id(source.getId())
                        .name(source.getName())
                        .code(source.getCode())
                        .build())
                .toList();
    }
}
