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

        // 🔥 FIX NGHIỆP VỤ:
        // 1. Nếu kéo sang WON (Chốt đơn) -> Ép luôn người kéo thành chủ sở hữu để tính KPI
        // 2. Nếu thẻ chưa có chủ -> Người kéo tự động nhận
        if (targetStageCode.equals("WON") || lead.getAssignedTo() == null) {
            lead.setAssignedTo(userId);
        }

        lead.setUpdatedAt(java.time.LocalDateTime.now());
        lead.setUpdatedBy(userId);

        CrmLead savedLead = leadRepository.save(lead);
        KanbanResponseDto.KanbanCardDto resultDto = mapToCardDto(savedLead);

        // Bước 2: Bắn pháo sáng Real-time (Rất nhanh vì lưu trên RAM)
        sseService.broadcastEvent("CARD_MOVED", Map.of(
                "card", resultDto,
                "oldStage", oldStage,
                "newStage", targetStageCode
        ), userId);

        // Bước 3: Gọi thằng đệ chạy ngầm đi ghi Log (Không block luồng chính)
        if (!oldStage.equals(targetStageCode)) {
            activityAsyncService.logStageChangeAsync(savedLead.getId(), oldStage, targetStageCode, userId);
        }
        return resultDto;
    }
}