package org.example.goalinproject.crm.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.crm.dto.request.QuickCaptureRequestDto;
import org.example.goalinproject.crm.dto.response.QuickCaptureResponseDto;
import org.example.goalinproject.crm.enums.LeadStage; // 🌟 IMPORT ENUM
import org.example.goalinproject.crm.enums.LeadType;  // 🌟 IMPORT ENUM
import org.example.goalinproject.crm.repository.CrmScoringRuleRepository;
import org.example.goalinproject.crm.repository.CrmTagRepository;
import org.example.goalinproject.crm.service.CrmLeadService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.CrmActivityRepository;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CrmLeadServiceImpl implements CrmLeadService {

    private final CrmLeadRepository leadRepository;
    private final CrmTagRepository tagRepository;
    private final CrmActivityRepository activityRepository;
    private final CrmScoringRuleRepository ruleRepository;

    @Override
    @Transactional
    public QuickCaptureResponseDto createQuickLead(QuickCaptureRequestDto request, Long instructorId) {
        CrmScoringRule rule = ruleRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("Chưa cấu hình bộ quy tắc chấm điểm CRM!"));

        int totalScore = calculateTotalScoreFromScratch(
                request.getStudentId(),
                request.getClassId(),
                request.getInstructorRating(),
                rule
        );

        // 🌟 ĐÃ SỬA: Nhận về kiểu LeadType (Enum)
        LeadType leadType = classifyLead(totalScore, rule);

        Long assignedSaleId = leadRepository.findNextSaleIdRoundRobin();
        if (assignedSaleId == null) {
            assignedSaleId = 1L;
        }

        CrmLead lead = CrmLead.builder()
                .studentId(request.getStudentId())
                .classId(request.getClassId())
                .currentStage(LeadStage.NEW) // 🌟 Gán thẳng Enum LeadStage
                .totalScore(totalScore)
                .leadType(leadType) // 🌟 Gán thẳng Enum LeadType
                .assignedTo(assignedSaleId)
                .createdBy(instructorId)
                .build();

        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            List<CrmTag> tags = tagRepository.findAllById(request.getTagIds());
            lead.setTags(new HashSet<>(tags));
        }

        lead = leadRepository.save(lead);

        if (request.getQuickNote() != null && !request.getQuickNote().trim().isEmpty()) {
            CrmActivity noteActivity = CrmActivity.builder()
                    .leadId(lead.getId())
                    .activityType("NOTE")
                    .content("Giảng viên ghi chú: " + request.getQuickNote())
                    .createdBy(instructorId)
                    .build();
            activityRepository.save(noteActivity);
        }

        return QuickCaptureResponseDto.builder()
                .leadId(lead.getId())
                .totalScore(totalScore)
                .leadType(leadType.name()) // 🌟 Ép kiểu về String cho Frontend đọc
                .assignedTo(assignedSaleId)
                .build();
    }

    @Override
    @Transactional
    public Map<String, Object> recalculateScore(Long leadId) {
        CrmLead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Lead"));

        CrmScoringRule rule = ruleRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("Chưa cấu hình rule"));

        int oldScore = lead.getTotalScore() != null ? lead.getTotalScore() : 0;

        // 🌟 ĐÃ SỬA: Lấy kiểu LeadType
        LeadType oldType = lead.getLeadType();

        int newScore = calculateTotalScoreFromScratch(lead.getStudentId(), lead.getClassId(), null, rule);

        // 🌟 ĐÃ SỬA: Nhận về kiểu LeadType
        LeadType newType = classifyLead(newScore, rule);

        lead.setTotalScore(newScore);
        lead.setLeadType(newType);
        leadRepository.save(lead);

        if (oldType != newType) {
            CrmActivity activity = CrmActivity.builder()
                    .leadId(lead.getId())
                    .activityType("STAGE_CHANGE")
                    .content("Hệ thống tự động thay đổi phân loại từ " +
                            (oldType != null ? oldType.name() : "N/A") + " sang " + newType.name() +
                            " (Điểm mới: " + newScore + ")")
                    .build();
            activityRepository.save(activity);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("old_score", oldScore);
        result.put("new_score", newScore);
        result.put("old_type", oldType != null ? oldType.name() : null); // Ép về String
        result.put("new_type", newType.name()); // Ép về String

        return result;
    }

    // =========================================================================================
    // CÁC HÀM HỖ TRỢ DÙNG CHUNG
    // =========================================================================================

    private int calculateTotalScoreFromScratch(Long studentId, Long classId, Integer instructorRating, CrmScoringRule rule) {
        int totalScore = 0;

        int rating = instructorRating != null ? instructorRating : 0;
        if (rating == 5) totalScore += rule.getRatingWeights().getStar5();
        else if (rating == 4) totalScore += rule.getRatingWeights().getStar4();
        else if (rating == 3) totalScore += rule.getRatingWeights().getStar3();

        if (classId != null && studentId != null) {
            int completedSchedules = leadRepository.countCompletedSchedulesByClass(classId);
            if (completedSchedules > 0) {
                int checkedInSchedules = leadRepository.countCheckedInSchedules(studentId, classId);
                double attendanceRate = ((double) checkedInSchedules / completedSchedules) * 100;
                if (attendanceRate >= 70.0) {
                    totalScore += rule.getAttendanceWeights().getAbove70Percent();
                } else {
                    totalScore += rule.getAttendanceWeights().getBelow70Percent();
                }
            }
        }

        if (studentId != null) {
            Long userId = leadRepository.findUserIdByStudentId(studentId);
            if (userId != null) {
                int discTestCount = leadRepository.countCompletedDiscTests(userId);
                int earnedDiscScore = discTestCount * rule.getDiscWeights().getPerTest();
                int maxDiscScore = rule.getDiscWeights().getMaxScore();
                totalScore += Math.min(earnedDiscScore, maxDiscScore);
            }
        }

        return totalScore;
    }

    // 🌟 ĐÃ SỬA: Hàm này giờ trả về trực tiếp Enum LeadType (Không có .name() nữa)
    private LeadType classifyLead(int totalScore, CrmScoringRule rule) {
        if (totalScore >= rule.getThresholds().getHotMin()) {
            return LeadType.HOT;
        } else if (totalScore >= rule.getThresholds().getWarmMin()) {
            return LeadType.WARM;
        }
        return LeadType.COLD;
    }
}