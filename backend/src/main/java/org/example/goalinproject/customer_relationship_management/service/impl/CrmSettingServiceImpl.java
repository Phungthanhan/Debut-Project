package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.dto.request.LeadSearchRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.AuditLogResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadSourceResponse;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.customer_relationship_management.dto.SettingDto.*;
import org.example.goalinproject.customer_relationship_management.service.CrmSettingService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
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
    private final UserRepository userRepository;


    // ================= PIPELINE =================
    @Override
    public List<PipelineDto> getAllPipelines() {
        return pipelineRepository.findAllByOrderByIdDesc().stream().map(p -> PipelineDto.builder()
                .id(p.getId())
                .name(p.getName())
                .isActive(p.getIsActive() != null ? p.getIsActive() : true)
                .webhookToken(p.getWebhookToken())
                .build()).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Long createPipeline(PipelineDto request, Long currentUserId) {
        CrmPipeline pipeline = CrmPipeline.builder()
                .name(request.getName())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        // 🌟 THÊM DÒNG NÀY ĐỂ LƯU VÀO DB
        pipeline = pipelineRepository.save(pipeline);

        // 🌟 GHI LOG TẠO MỚI PIPELINE
        crmAuditLogRepository.save(CrmAuditLog.builder()
                .actionType("CREATE_PIPELINE")
                .description("Tạo mới Luồng bán hàng: " + pipeline.getName())
                .createdBy(currentUserId)
                .build());

        // Lúc này pipeline.getId() mới có giá trị thực tế
        return pipeline.getId();
    }

    @Override
    @Transactional
    public void updatePipeline(Long id, PipelineDto request, Long currentUserId) {
        CrmPipeline pipeline = pipelineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Pipeline"));
        String oldName = pipeline.getName();
        pipeline.setName(request.getName());
        if (request.getIsActive() != null) {
            pipeline.setIsActive(request.getIsActive()); // 🌟 LƯU IS_ACTIVE
        }
        pipelineRepository.save(pipeline);

        crmAuditLogRepository.save(CrmAuditLog.builder()
                .actionType("UPDATE_PIPELINE")
                .description(String.format("Cập nhật Luồng bán hàng #%d (Đổi tên: '%s' -> '%s')", id, oldName, request.getName()))
                .createdBy(currentUserId)
                .build());
    }

    @Override
    @Transactional
    public void deletePipeline(Long id) {
        long leadCount = countLeadsInPipeline(id);
        if (leadCount > 0) {
            throw new RuntimeException("Pipeline này đang chứa " + leadCount + " khách hàng. Vui lòng sử dụng chức năng Di tản (Fallback) để xóa.");
        }

        // Nếu rỗng thì xóa luôn Stage trước, rồi xóa Pipeline (Tránh lỗi khóa ngoại Constraint Violation)
        stageRepository.deleteByPipelineId(id);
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
    public Long createStage(StageDto request, Long currentUserId) {

        if (Boolean.TRUE.equals(request.getIsWonStage()) && stageRepository.existsByPipelineIdAndIsWonStageTrue(request.getPipelineId())) {
            throw new RuntimeException("Mỗi luồng chỉ được phép có duy nhất 1 bước THÀNH CÔNG (WON).");
        }
        if (Boolean.TRUE.equals(request.getIsLostStage()) && stageRepository.existsByPipelineIdAndIsLostStageTrue(request.getPipelineId())) {
            throw new RuntimeException("Mỗi luồng chỉ được phép có duy nhất 1 bước THẤT BẠI (LOST).");
        }

        if (stageRepository.existsByPipelineIdAndOrderIndex(request.getPipelineId(), request.getOrderIndex())) {
            throw new IllegalArgumentException("Số thứ tự " + request.getOrderIndex() + " đã tồn tại trong Luồng này. Vui lòng chọn số khác!");
        }

        CrmStage stage = CrmStage.builder()
                .pipelineId(request.getPipelineId())
                .name(request.getName())
                .color(request.getColor())
                .orderIndex(request.getOrderIndex())
                .probability(request.getProbability())
                .isWonStage(request.getIsWonStage() != null ? request.getIsWonStage() : false) // 🌟 LƯU CỜ
                .isLostStage(request.getIsLostStage() != null ? request.getIsLostStage() : false) // 🌟 LƯU CỜ
                .build();
        stage = stageRepository.save(stage);
        crmAuditLogRepository.save(CrmAuditLog.builder()
                .actionType("CREATE_STAGE")
                .description(String.format("Thêm Bước '%s' vào Pipeline #%d", stage.getName(), request.getPipelineId()))
                .createdBy(currentUserId)
                .build());

        return stage.getId();
    }

    @Override
    @Transactional
    public void updateStage(Long id, StageDto request, Long currentUserId) {
        CrmStage stage = stageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Stage"));

        if (Boolean.TRUE.equals(request.getIsWonStage()) && stageRepository.existsByPipelineIdAndIsWonStageTrueAndIdNot(stage.getPipelineId(), id)) {
            throw new RuntimeException("Mỗi luồng chỉ được phép có duy nhất 1 bước THÀNH CÔNG (WON).");
        }
        if (Boolean.TRUE.equals(request.getIsLostStage()) && stageRepository.existsByPipelineIdAndIsLostStageTrueAndIdNot(stage.getPipelineId(), id)) {
            throw new RuntimeException("Mỗi luồng chỉ được phép có duy nhất 1 bước THẤT BẠI (LOST).");
        }
        if (stageRepository.existsByPipelineIdAndOrderIndexAndIdNot(stage.getPipelineId(), request.getOrderIndex(), id)) {
            throw new IllegalArgumentException("Số thứ tự " + request.getOrderIndex() + " đã bị trùng với một bước khác. Vui lòng chọn số khác!");
        }
        stage.setName(request.getName());
        stage.setColor(request.getColor());
        stage.setOrderIndex(request.getOrderIndex());
        stage.setProbability(request.getProbability());

        if (request.getIsWonStage() != null) stage.setIsWonStage(request.getIsWonStage()); // 🌟 LƯU CỜ
        if (request.getIsLostStage() != null) stage.setIsLostStage(request.getIsLostStage()); // 🌟 LƯU CỜ

        stageRepository.save(stage);
        crmAuditLogRepository.save(CrmAuditLog.builder()
                .actionType("UPDATE_STAGE")
                .description("Cập nhật thông tin/màu sắc của Bước ID #" + id)
                .createdBy(currentUserId)
                .build());
    }

    @Override
    @Transactional
    public void deleteStage(Long id, Long currentUserId) {
        // 🌟 Bịt lỗ hổng: Check xem Cột này có đang chứa khách không
        long leadCount = crmLeadRepository.countLeadsByStageIdAndFilter(id, new LeadSearchRequest());
        // (Hoặc nếu bạn có hàm crmLeadRepository.countByStageId(id) thì dùng nó sẽ tối ưu hơn)

        if (leadCount > 0) {
            throw new RuntimeException("Cột này đang chứa khách hàng. Không thể xóa! Bạn phải kéo khách hàng sang cột khác trước.");
        }

        CrmStage stage = stageRepository.findById(id).orElseThrow();
        String stageName = stage.getName();

        stageRepository.deleteById(id);

        crmAuditLogRepository.save(CrmAuditLog.builder()
                .actionType("DELETE_STAGE")
                .description("Đã xóa vĩnh viễn Bước: " + stageName)
                .createdBy(currentUserId)
                .build());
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
    public void deletePipelineWithFallback(Long pipelineId, Long fallbackPipelineId, Long currentUserId) {
        if (pipelineId.equals(fallbackPipelineId)) {
            throw new RuntimeException("Pipeline nhận nuôi không được trùng với Pipeline bị xóa.");
        }

        // 1. Tìm cột đầu tiên của Pipeline nhận nuôi
        Long fallbackStageId = stageRepository.findFirstByPipelineIdOrderByOrderIndexAsc(fallbackPipelineId)
                .map(CrmStage::getId)
                .orElseThrow(() -> new RuntimeException("Luồng nhận nuôi chưa có Cột (Stage) nào. Vui lòng tạo ít nhất 1 Cột cho luồng mới trước khi di tản dữ liệu!"));

        CrmPipeline oldPipeline = pipelineRepository.findById(pipelineId).orElseThrow();
        CrmPipeline newPipeline = pipelineRepository.findById(fallbackPipelineId).orElseThrow();

        // 🌟 FIX LỖI FOREIGN KEY: Lấy TOÀN BỘ 100% Lead (Cả Active lẫn Won/Lost) để dời đi
        List<CrmLead> allLeadsToMigrate = crmLeadRepository.findByPipelineId(pipelineId);

        for (CrmLead lead : allLeadsToMigrate) {
            lead.setPipelineId(fallbackPipelineId);
            lead.setStageId(fallbackStageId); // Thả tất cả vào cột đầu tiên của nhà mới
        }

        // Lưu toàn bộ khách hàng sang nhà mới
        crmLeadRepository.saveAll(allLeadsToMigrate);

        // 🌟 BÂY GIỜ XÓA SẼ KHÔNG BỊ LỖI DB NỮA VÌ NHÀ CŨ ĐÃ TRỐNG TRƠN
        stageRepository.deleteByPipelineId(pipelineId);
        pipelineRepository.deleteById(pipelineId);

        // Ghi Log
        crmAuditLogRepository.save(CrmAuditLog.builder()
                .actionType("DELETE_PIPELINE_FALLBACK")
                .description(String.format("Xóa Luồng '%s' và di dời %d khách hàng sang Luồng '%s'",
                        oldPipeline.getName(), allLeadsToMigrate.size(), newPipeline.getName()))
                .createdBy(currentUserId)
                .build());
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

    @Override
    @Transactional(readOnly = true)
    public long countLeadsInPipeline(Long pipelineId) {
        return crmLeadRepository.countByPipelineId(pipelineId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getAuditLogs(String keyword, String actionType, LocalDateTime startDate, LocalDateTime endDate, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        // 🌟 BIẾN HÓA NULL THÀNH CHUỖI RỖNG ĐỂ CHỐNG LỖI BYTEA POSTGRESQL
        String safeKeyword = (keyword == null) ? "" : keyword;
        String safeActionType = (actionType == null) ? "" : actionType;

        // Gọi hàm search với tham số đã được làm sạch
        Page<CrmAuditLog> logs = crmAuditLogRepository.searchAuditLogs(safeKeyword, safeActionType, startDate, endDate, pageable);

        // Map sang DTO
        return logs.map(log -> {
            String creatorName = userRepository.findById(log.getCreatedBy())
                    .map(User::getFullName)
                    .orElse("Admin #" + log.getCreatedBy());

            return AuditLogResponse.builder()
                    .id(log.getId())
                    .actionType(log.getActionType())
                    .description(log.getDescription())
                    .createdBy(log.getCreatedBy())
                    .creatorName(creatorName)
                    .createdAt(log.getCreatedAt())
                    .build();
        });
    }
}
