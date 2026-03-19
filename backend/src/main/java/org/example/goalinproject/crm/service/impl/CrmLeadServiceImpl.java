package org.example.goalinproject.crm.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // 🌟 ĐÃ THÊM LOG
import org.example.goalinproject.crm.dto.request.ConvertLeadRequestDto;
import org.example.goalinproject.crm.dto.request.QuickCaptureRequestDto;
import org.example.goalinproject.crm.dto.request.SendSingleEmailRequestDto; // 🌟 ĐÃ THÊM IMPORT
import org.example.goalinproject.crm.dto.response.QuickCaptureResponseDto;
<<<<<<< HEAD
import org.example.goalinproject.crm.enums.LeadStage; // 🌟 IMPORT ENUM
import org.example.goalinproject.crm.enums.LeadType;  // 🌟 IMPORT ENUM
import org.example.goalinproject.crm.repository.CrmScoringRuleRepository;
import org.example.goalinproject.crm.repository.CrmTagRepository;
=======
import org.example.goalinproject.crm.dto.response.SaleStaffResponseDto;
import org.example.goalinproject.crm.enums.LeadStage;
import org.example.goalinproject.crm.enums.LeadType;
import org.example.goalinproject.repository.CrmScoringRuleRepository;
import org.example.goalinproject.repository.CrmTagRepository;
import org.example.goalinproject.crm.service.CrmCampaignService;
>>>>>>> 85948888546c943235a89129afc7dcde84e3c284
import org.example.goalinproject.crm.service.CrmLeadService;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.*;
<<<<<<< HEAD
import org.example.goalinproject.repository.CrmActivityRepository;
import org.example.goalinproject.repository.CrmLeadRepository;
=======
import org.example.goalinproject.repository.*;
>>>>>>> 85948888546c943235a89129afc7dcde84e3c284
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j // 🌟 ĐÃ THÊM ANNOTATION LOG
public class CrmLeadServiceImpl implements CrmLeadService {

    private final CrmLeadRepository leadRepository;
    private final CrmTagRepository tagRepository;
    private final CrmActivityRepository activityRepository;
    private final CrmScoringRuleRepository ruleRepository;
    private final ClassParticipationRepository participationRepository;
    private final UserRepository userRepository;
    private final CrmWorkflowRepository workflowRepository;
    private final CrmCampaignService campaignService;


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

<<<<<<< HEAD
        // 🌟 ĐÃ SỬA: Nhận về kiểu LeadType (Enum)
        LeadType leadType = classifyLead(totalScore, rule);

        Long assignedSaleId = leadRepository.findNextSaleIdRoundRobin();
        if (assignedSaleId == null) {
            assignedSaleId = 1L;
        }
=======
        LeadType leadType = classifyLead(totalScore, rule);

        Long assignedSaleId = leadRepository.findNextSaleIdRoundRobin();
        if (assignedSaleId == null) assignedSaleId = 1L;
>>>>>>> 85948888546c943235a89129afc7dcde84e3c284

        CrmLead lead = CrmLead.builder()
                .studentId(request.getStudentId())
                .classId(request.getClassId())
<<<<<<< HEAD
                .currentStage(LeadStage.NEW) // 🌟 Gán thẳng Enum LeadStage
=======
                .currentStage(LeadStage.NEW)
>>>>>>> 85948888546c943235a89129afc7dcde84e3c284
                .totalScore(totalScore)
                .leadType(leadType) // 🌟 Gán thẳng Enum LeadType
                .assignedTo(assignedSaleId)
                .createdBy(instructorId)
                .build();

        if (request.getTags() != null && !request.getTags().isEmpty()) {
            Set<CrmTag> leadTags = new HashSet<>();
            for (String tagInput : request.getTags()) {
                String inputTrimmed = tagInput.trim();

                Optional<CrmTag> existingTag = tagRepository.findByCodeIgnoreCase(inputTrimmed);

                if (existingTag.isPresent()) {
                    leadTags.add(existingTag.get());
                } else {
                    String normalizedCode = normalizeTagCode(inputTrimmed);

                    CrmTag tag = tagRepository.findByCodeIgnoreCase(normalizedCode).orElseGet(() -> {
                        CrmTag newTag = CrmTag.builder()
                                .code(normalizedCode)
                                .name(inputTrimmed.startsWith("#") ? inputTrimmed.substring(1) : inputTrimmed)
                                .color("#6366f1")
                                .isActive(true)
                                .build();
                        return tagRepository.save(newTag);
                    });
                    leadTags.add(tag);
                }
            }
            lead.setTags(leadTags);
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
<<<<<<< HEAD
                .leadType(leadType.name()) // 🌟 Ép kiểu về String cho Frontend đọc
=======
                .leadType(leadType.name())
>>>>>>> 85948888546c943235a89129afc7dcde84e3c284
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
<<<<<<< HEAD

        // 🌟 ĐÃ SỬA: Lấy kiểu LeadType
        LeadType oldType = lead.getLeadType();

        int newScore = calculateTotalScoreFromScratch(lead.getStudentId(), lead.getClassId(), null, rule);

        // 🌟 ĐÃ SỬA: Nhận về kiểu LeadType
=======
        LeadType oldType = lead.getLeadType();

        int newScore = calculateTotalScoreFromScratch(lead.getStudentId(), lead.getClassId(), null, rule);
>>>>>>> 85948888546c943235a89129afc7dcde84e3c284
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

        // ====================================================================
        // 🌟 NHÁNH 3: BẮN SỰ KIỆN "BECAME_HOT" (ĐÃ HOÀN THIỆN TODO)
        // ====================================================================
        if (newType == LeadType.HOT && oldType != LeadType.HOT) {
            log.info("🔥 [Event] Phát hiện Lead ID {} vừa lên hạng KHÁCH NÓNG! Kích hoạt Bot...", lead.getId());

            List<org.example.goalinproject.entity.CrmWorkflow> hotWorkflows = workflowRepository.findAll().stream()
                    .filter(w -> w.getIsActive() && "BECAME_HOT".equals(w.getTriggerType()))
                    .toList();

            for (org.example.goalinproject.entity.CrmWorkflow w : hotWorkflows) {
                if ("SEND_EMAIL".equals(w.getActionType()) && w.getActionTemplateId() != null) {
                    log.info("📧 [Bot] Đang gửi chùm Email VIP chăm sóc tức thì cho khách Nóng...");

                    // 🌟 Khởi tạo DTO gửi cá nhân
                    SendSingleEmailRequestDto singleRequest = new SendSingleEmailRequestDto();
                    singleRequest.setTemplateId(w.getActionTemplateId());
                    singleRequest.setStudentId(lead.getStudentId());

                    // Tạo mã JobID định danh cho chiến dịch này
                    String jobId = "AUTO-HOT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

                    // Bắn sang Campaign Service để chạy ngầm
                    campaignService.sendSingleEmailAsync(singleRequest, jobId);
                }
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("old_score", oldScore);
        result.put("new_score", newScore);
<<<<<<< HEAD
        result.put("old_type", oldType != null ? oldType.name() : null); // Ép về String
        result.put("new_type", newType.name()); // Ép về String
=======
        result.put("old_type", oldType != null ? oldType.name() : null);
        result.put("new_type", newType.name());
>>>>>>> 85948888546c943235a89129afc7dcde84e3c284

        return result;
    }

    // ====================================================================
    // 🚀 API-CRM-106: LOGIC CHỐT ĐƠN (CONVERT LEAD)
    // ====================================================================
    @Override
    @Transactional
    public Map<String, Object> convertLead(Long leadId, ConvertLeadRequestDto request, Long saleId) {
        CrmLead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng tiềm năng với ID: " + leadId));

        if (lead.getCurrentStage() == LeadStage.WON) {
            throw new RuntimeException("Khách hàng này đã được chốt đơn thành công trước đó!");
        }

        String regDataJson = "{\"final_price\": " + request.getFinalPrice() + "}";

        ClassParticipation participation = ClassParticipation.builder()
                .classId(request.getClassId())
                .studentId(lead.getStudentId())
                .registrationData(regDataJson)
                .status(ParticipationStatus .REGISTERED)
                .build();

        participation = participationRepository.save(participation);

        lead.setCurrentStage(LeadStage.WON);
        leadRepository.save(lead);

        CrmActivity activity = CrmActivity.builder()
                .leadId(lead.getId())
                .activityType("STAGE_CHANGE")
                .outcome("SUCCESS")
                .content("🎉 CHỐT ĐƠN THÀNH CÔNG! Đã ghi danh học viên vào Lớp học ID: " + request.getClassId() +
                        " với giá: " + request.getFinalPrice() + " VNĐ")
                .createdBy(saleId)
                .build();
        activityRepository.save(activity);

        Map<String, Object> response = new HashMap<>();
        response.put("crm_status", LeadStage.WON.name());
        response.put("participation_id", participation.getId());

        return response;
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

<<<<<<< HEAD
    // 🌟 ĐÃ SỬA: Hàm này giờ trả về trực tiếp Enum LeadType (Không có .name() nữa)
=======
>>>>>>> 85948888546c943235a89129afc7dcde84e3c284
    private LeadType classifyLead(int totalScore, CrmScoringRule rule) {
        if (totalScore >= rule.getThresholds().getHotMin()) {
            return LeadType.HOT;
        } else if (totalScore >= rule.getThresholds().getWarmMin()) {
            return LeadType.WARM;
        }
        return LeadType.COLD;
<<<<<<< HEAD
=======
    }

    private String normalizeTagCode(String name) {
        if (name == null || name.trim().isEmpty()) return "";

        String temp = name.trim().toLowerCase();
        temp = Normalizer.normalize(temp, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        temp = pattern.matcher(temp).replaceAll("");
        temp = temp.replace("đ", "d").replace("đ", "d");

        temp = temp.replaceAll("[^a-z0-9]+", "_");
        temp = temp.replaceAll("^_|_$", "");

        return "#" + temp;
    }

    // ====================================================================
    // 🚀 API: LẤY DANH SÁCH NHÂN VIÊN SALE
    // ====================================================================
    @Override
    public List<SaleStaffResponseDto> getSalesStaffList() {
        List<User> sales = userRepository.findByRoles_Name("OFFICE_STAFF");

        return sales.stream().map(user -> org.example.goalinproject.crm.dto.response.SaleStaffResponseDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName() != null ? user.getFullName() : user.getEmail())
                .build()
        ).toList();
    }

    // ====================================================================
    // 🚀 API: CHỈ ĐỊNH LEAD THỦ CÔNG
    // ====================================================================
    @Override
    @Transactional
    public Map<String, Object> assignLeadManually(Long leadId, org.example.goalinproject.crm.dto.request.AssignLeadRequestDto request, Long assignerId) {
        CrmLead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng tiềm năng với ID: " + leadId));

        Long oldSaleId = lead.getAssignedTo();
        Long newSaleId = request.getSaleId();

        if (newSaleId.equals(oldSaleId)) {
            throw new RuntimeException("Khách hàng này hiện đã và đang được phụ trách bởi nhân viên này rồi!");
        }

        User newSale = userRepository.findById(newSaleId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên Sale với ID: " + newSaleId));

        lead.setAssignedTo(newSaleId);
        leadRepository.save(lead);

        String oldSaleName = "Chưa phân công";
        if (oldSaleId != null) {
            oldSaleName = userRepository.findById(oldSaleId)
                    .map(u -> u.getFullName() != null ? u.getFullName() : u.getEmail())
                    .orElse("Sale ID: " + oldSaleId);
        }

        String newSaleName = newSale.getFullName() != null ? newSale.getFullName() : newSale.getEmail();

        CrmActivity activity = CrmActivity.builder()
                .leadId(lead.getId())
                .activityType("ASSIGNMENT")
                .content("Quản lý đã thay đổi người phụ trách. Từ [" + oldSaleName + "] chuyển sang [" + newSaleName + "]")
                .createdBy(assignerId)
                .build();
        activityRepository.save(activity);

        Map<String, Object> response = new HashMap<>();
        response.put("lead_id", lead.getId());
        response.put("assigned_to", newSaleId);
        response.put("assigned_name", newSaleName);
        response.put("message", "Đã phân công lại khách hàng thành công!");

        return response;
    }

    // ====================================================================
    // 🚀 API: LẤY DANH SÁCH TẤT CẢ LEAD
    // ====================================================================
    @Override
    public List<org.example.goalinproject.crm.dto.response.LeadResponseDto> getAllLeads() {
        List<CrmLead> leads = leadRepository.findAll();

        return leads.stream().map(lead -> {
            String stuName = "Chưa cập nhật";
            String stuEmail = "Chưa có email";

            if (lead.getStudentId() != null) {
                Long userId = leadRepository.findUserIdByStudentId(lead.getStudentId());
                if (userId != null) {
                    User u = userRepository.findById(userId).orElse(null);
                    if (u != null) {
                        stuName = u.getFullName() != null ? u.getFullName() : "Học viên #" + lead.getStudentId();
                        stuEmail = u.getEmail() != null ? u.getEmail() : "Chưa có email";
                    }
                }
            }

            return org.example.goalinproject.crm.dto.response.LeadResponseDto.builder()
                    .id(lead.getId())
                    .studentId(lead.getStudentId())
                    .studentName(stuName)
                    .studentEmail(stuEmail)
                    .classId(lead.getClassId())
                    .currentStage(lead.getCurrentStage() != null ? lead.getCurrentStage().name() : "NEW")
                    .totalScore(lead.getTotalScore() != null ? lead.getTotalScore() : 0)
                    .leadType(lead.getLeadType() != null ? lead.getLeadType().name() : "COLD")
                    .assignedTo(lead.getAssignedTo())
                    .createdAt(lead.getCreatedAt() != null ? lead.getCreatedAt().toString() : "")
                    .build();
        }).toList();
>>>>>>> 85948888546c943235a89129afc7dcde84e3c284
    }
}