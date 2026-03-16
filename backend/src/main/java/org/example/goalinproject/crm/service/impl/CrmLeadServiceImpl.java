package org.example.goalinproject.crm.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.crm.dto.request.QuickCaptureRequestDto;
import org.example.goalinproject.crm.dto.response.QuickCaptureResponseDto;
import org.example.goalinproject.crm.repository.CrmScoringRuleRepository;
import org.example.goalinproject.crm.repository.CrmTagRepository;
import org.example.goalinproject.crm.service.CrmLeadService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.crm.repository.*; // Nhớ check lại đường dẫn import repository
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
        // Lấy cấu hình điểm
        CrmScoringRule rule = ruleRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("Chưa cấu hình bộ quy tắc chấm điểm CRM!"));

        // 🌟 GỌI HÀM DÙNG CHUNG ĐỂ TÍNH ĐIỂM
        int totalScore = calculateTotalScoreFromScratch(
                request.getStudentId(),
                request.getClassId(),
                request.getInstructorRating(), // Truyền thêm rating lúc tạo Lead
                rule
        );

        // 🌟 GỌI HÀM DÙNG CHUNG ĐỂ PHÂN LOẠI HOT/WARM
        String leadType = classifyLead(totalScore, rule);

        // Tự động chia Sale
        Long assignedSaleId = leadRepository.findNextSaleIdRoundRobin();
        if (assignedSaleId == null) {
            assignedSaleId = 1L; // Fallback
        }

        // Lưu Database
        CrmLead lead = CrmLead.builder()
                .studentId(request.getStudentId())
                .classId(request.getClassId())
                .currentStage("NEW")
                .totalScore(totalScore)
                .leadType(leadType)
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
                    .lead(lead)
                    .activityType("NOTE")
                    .content("Giảng viên ghi chú: " + request.getQuickNote())
                    .createdBy(instructorId)
                    .build();
            activityRepository.save(noteActivity);
        }

        return QuickCaptureResponseDto.builder()
                .leadId(lead.getId())
                .totalScore(totalScore)
                .leadType(leadType)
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
        String oldType = lead.getLeadType();

        // 🌟 GỌI HÀM DÙNG CHUNG ĐỂ TÍNH ĐIỂM (Lúc tính lại thì Rating mặc định là null hoặc lấy từ DB nếu có lưu)
        int newScore = calculateTotalScoreFromScratch(lead.getStudentId(), lead.getClassId(), null, rule);

        // 🌟 GỌI HÀM DÙNG CHUNG ĐỂ PHÂN LOẠI
        String newType = classifyLead(newScore, rule);

        lead.setTotalScore(newScore);
        lead.setLeadType(newType);
        leadRepository.save(lead);

        if (!oldType.equals(newType)) {
            CrmActivity activity = CrmActivity.builder()
                    .lead(lead)
                    .activityType("STAGE_CHANGE")
                    .content("Hệ thống tự động thay đổi phân loại từ " + oldType + " sang " + newType + " (Điểm mới: " + newScore + ")")
                    .build();
            activityRepository.save(activity);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("old_score", oldScore);
        result.put("new_score", newScore);
        result.put("old_type", oldType);
        result.put("new_type", newType);

        return result;
    }

    // =========================================================================================
    // CÁC HÀM HỖ TRỢ DÙNG CHUNG (Để không phải viết lặp lại code)
    // =========================================================================================

    private int calculateTotalScoreFromScratch(Long studentId, Long classId, Integer instructorRating, CrmScoringRule rule) {
        int totalScore = 0;

        // 1. Điểm Rating
        int rating = instructorRating != null ? instructorRating : 0;
        if (rating == 5) totalScore += rule.getRatingWeights().getStar5();
        else if (rating == 4) totalScore += rule.getRatingWeights().getStar4();
        else if (rating == 3) totalScore += rule.getRatingWeights().getStar3();

        // 2. Điểm chuyên cần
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

        // 3. Điểm DISC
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

    private String classifyLead(int totalScore, CrmScoringRule rule) {
        if (totalScore >= rule.getThresholds().getHotMin()) {
            return "HOT";
        } else if (totalScore >= rule.getThresholds().getWarmMin()) {
            return "WARM";
        }
        return "COLD";
    }
}