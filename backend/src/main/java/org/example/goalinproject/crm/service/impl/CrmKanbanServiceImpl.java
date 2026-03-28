package org.example.goalinproject.crm.service.impl;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.exception.DataConflictException;
import org.example.goalinproject.crm.dto.response.KanbanResponseDto;
import org.example.goalinproject.crm.service.CrmActivityAsyncService;
import org.example.goalinproject.crm.service.CrmSseService;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.crm.enums.LeadStage;
import org.example.goalinproject.crm.enums.LeadType;
import org.example.goalinproject.crm.enums.SlaStatus;
import org.example.goalinproject.crm.service.CrmKanbanService;
import org.example.goalinproject.referral.service.ReferralService;
import org.example.goalinproject.repository.CrmActivityRepository;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CrmKanbanServiceImpl implements CrmKanbanService {

    private final CrmLeadRepository leadRepository;
    private final CrmActivityRepository activityRepository;
    private final CrmSseService sseService;
    private final CrmActivityAsyncService activityAsyncService;
    private final ReferralService referralService;

    // 🔥 FIX LỖI 1: Thay `record` bằng Class tĩnh dùng Lombok cho chắc cú 100%
    @Data
    @AllArgsConstructor
    public static class KanbanStageConfig {
        private LeadStage stage;
        private String name;
    }

    // Khai báo cấu hình các cột
    private static final List<KanbanStageConfig> STAGES = List.of(
            new KanbanStageConfig(LeadStage.NEW, "Mới tạo"),
            new KanbanStageConfig(LeadStage.CONTACTING, "Đang tư vấn"),
            new KanbanStageConfig(LeadStage.CONSIDERING, "Đang cân nhắc"),
            new KanbanStageConfig(LeadStage.WON, "Chốt thành công"),
            new KanbanStageConfig(LeadStage.LOST, "Thất bại")
    );

    @Override
    @Transactional(readOnly = true)
    public KanbanResponseDto getInitialBoard(Long assigneeId) {
        List<KanbanResponseDto.KanbanStageDto> stageDtos = STAGES.stream().map(config -> {

            // Dùng .getStage() thay vì .stage()
            long totalCards = (assigneeId == null)
                    ? leadRepository.countByCurrentStage(config.getStage())
                    : leadRepository.countByCurrentStageAndAssignedTo(config.getStage(), assigneeId);

            PageRequest pageable = PageRequest.of(0, 20);
            Page<CrmLead> leadPage = (assigneeId == null)
                    ? leadRepository.findByCurrentStageOrderBySlaDeadlineAsc(config.getStage(), pageable)
                    : leadRepository.findByCurrentStageAndAssignedToOrderBySlaDeadlineAsc(config.getStage(), assigneeId, pageable);

            String nextCursor = leadPage.hasNext() ? "page=1" : null;

            return KanbanResponseDto.KanbanStageDto.builder()
                    // 🔥 FIX LỖI 2: Thêm .name() để ép Enum sang String cho DTO
                    .code(config.getStage().name())
                    .name(config.getName())
                    .totalCards(totalCards)
                    .nextCursor(nextCursor)
                    .cards(leadPage.getContent().stream().map(this::mapToCardDto).collect(Collectors.toList()))
                    .build();
        }).collect(Collectors.toList());

        return KanbanResponseDto.builder().stages(stageDtos).build();
    }

    private KanbanResponseDto.KanbanCardDto mapToCardDto(CrmLead lead) {
        return KanbanResponseDto.KanbanCardDto.builder()
                .id(lead.getId())
                .studentName("Khách hàng #" + lead.getStudentId())
                .avatar(null) // Để Frontend tự động bắt chữ cái đầu làm Avatar
                .totalScore(lead.getTotalScore() != null ? lead.getTotalScore() : 0)
                // Đảm bảo Enum được ép sang String .name()
                .leadType(lead.getLeadType() != null ? lead.getLeadType().name() : LeadType.COLD.name())
                .slaStatus(determineSlaStatus(lead.getSlaDeadline()).name())
                .version(lead.getVersion())
                .build();
    }

    private SlaStatus determineSlaStatus(LocalDateTime slaDeadline) {
        if (slaDeadline == null) return SlaStatus.NORMAL;
        if (slaDeadline.isBefore(LocalDateTime.now())) {
            return SlaStatus.VIOLATED;
        }
        return SlaStatus.NORMAL;
    }
    @Override
    @Transactional
    public KanbanResponseDto.KanbanCardDto moveCard(Long cardId, String targetStageCode, Integer currentVersion, Long userId) {
        CrmLead lead = leadRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thẻ"));

        if (!lead.getVersion().equals(currentVersion)) {
            throw new DataConflictException("Dữ liệu thẻ đã bị thay đổi.");
        }

        String oldStage = lead.getCurrentStage().name();
        lead.setCurrentStage(LeadStage.valueOf(targetStageCode));

        if (targetStageCode.equals("WON") || lead.getAssignedTo() == null) {
            lead.setAssignedTo(userId);
        }

        lead.setUpdatedAt(java.time.LocalDateTime.now());
        lead.setUpdatedBy(userId);

        // 1. CHỐT LƯU THẺ LEAD VÀO DATABASE TRƯỚC CHO AN TOÀN
        CrmLead savedLead = leadRepository.save(lead);
        KanbanResponseDto.KanbanCardDto resultDto = mapToCardDto(savedLead);

        // 2. BẮN SSE REAL-TIME CHO CÁC SALE KHÁC THẤY
        sseService.broadcastEvent("CARD_MOVED", Map.of(
                "card", resultDto,
                "oldStage", oldStage,
                "newStage", targetStageCode
        ), userId);

        // 3. GHI LOG LỊCH SỬ KÉO THẺ
        if (!oldStage.equals(targetStageCode)) {
            activityAsyncService.logStageChangeAsync(savedLead.getId(), oldStage, targetStageCode, userId);

            // 🔥 CHÈN CÒ REFERRAL VÀO ĐÂY: CHỈ BẮN KHI THỰC SỰ CHUYỂN TỪ CỘT KHÁC SANG WON
            if (targetStageCode.equals("WON")) {
                try {
                    // Check Null bảo vệ: Chắc chắn khách này đã được map với 1 tài khoản User
                    if (savedLead.getStudentId() != null) {
                        referralService.triggerReferralForSuccessfulLead(savedLead.getStudentId());
                    }
                } catch (Exception e) {
                    System.err.println("Tiến trình kéo thẻ OK, nhưng lỗi ngầm khi tạo Referral: " + e.getMessage());
                }
            }
        }

        return resultDto;
    }
}