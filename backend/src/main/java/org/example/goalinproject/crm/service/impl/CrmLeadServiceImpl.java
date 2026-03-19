package org.example.goalinproject.crm.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.crm.dto.request.AssignLeadRequestDto;
import org.example.goalinproject.crm.dto.request.ConvertLeadRequestDto;
import org.example.goalinproject.crm.dto.request.QuickCaptureRequestDto;
import org.example.goalinproject.crm.dto.response.LeadResponseDto;
import org.example.goalinproject.crm.dto.response.QuickCaptureResponseDto;
import org.example.goalinproject.crm.dto.response.SaleStaffResponseDto;
import org.example.goalinproject.crm.enums.LeadStage; // 🌟 IMPORT ENUM
import org.example.goalinproject.crm.enums.LeadType;  // 🌟 IMPORT ENUM
import org.example.goalinproject.crm.repository.CrmScoringRuleRepository;
import org.example.goalinproject.crm.repository.CrmTagRepository;
import org.example.goalinproject.crm.service.CrmLeadService;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.ClassParticipationRepository;
import org.example.goalinproject.repository.CrmActivityRepository;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.goalinproject.repository.UserRepository;
import org.example.goalinproject.crm.dto.response.SaleStaffResponseDto;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class CrmLeadServiceImpl implements CrmLeadService {

    private final CrmLeadRepository leadRepository;
    private final CrmTagRepository tagRepository;
    private final CrmActivityRepository activityRepository;
    private final CrmScoringRuleRepository ruleRepository;
    private final ClassParticipationRepository participationRepository; // 🌟 THÊM REPOSITORY ĐỂ LƯU VÀO LỚP
    private final UserRepository userRepository;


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

        LeadType leadType = classifyLead(totalScore, rule);

        Long assignedSaleId = leadRepository.findNextSaleIdRoundRobin();
        if (assignedSaleId == null) assignedSaleId = 1L;

        CrmLead lead = CrmLead.builder()
                .studentId(request.getStudentId())
                .classId(request.getClassId())
                .currentStage(LeadStage.NEW)
                .totalScore(totalScore)
                .leadType(leadType)
                .assignedTo(assignedSaleId)
                .createdBy(instructorId)
                .build();

        // 🌟 LOGIC TỰ ĐỘNG CHUẨN HÓA VÀ TẠO TAG MỚI
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            Set<CrmTag> leadTags = new HashSet<>();
            for (String tagInput : request.getTags()) {
                String inputTrimmed = tagInput.trim();

                // 1. Tìm xem mã chính xác (bỏ qua Hoa/Thường) đã có chưa? (VD: input là "#DuHoc" hoặc "#duhoc")
                Optional<CrmTag> existingTag = tagRepository.findByCodeIgnoreCase(inputTrimmed);

                if (existingTag.isPresent()) {
                    leadTags.add(existingTag.get()); // Nếu có rồi thì lấy dùng luôn
                } else {
                    // 2. Nếu chưa có, tiến hành chuẩn hóa tiếng Việt thành mã code mới
                    String normalizedCode = normalizeTagCode(inputTrimmed);

                    // 3. Tìm lại một lần nữa theo mã đã chuẩn hóa
                    CrmTag tag = tagRepository.findByCodeIgnoreCase(normalizedCode).orElseGet(() -> {
                        CrmTag newTag = CrmTag.builder()
                                .code(normalizedCode)
                                // Làm đẹp tên: Nếu user gõ "#depzai", ta cắt dấu # đi để tên hiển thị là "depzai"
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
                .leadType(leadType.name())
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

        // 3. Khóa thẻ Kanban (Chuyển sang WON)
        lead.setCurrentStage(LeadStage.WON);
        leadRepository.save(lead);

        // 4. Ghi vết ăn mừng vào Timeline
        CrmActivity activity = CrmActivity.builder()
                .leadId(lead.getId())
                .activityType("STAGE_CHANGE")
                .outcome("SUCCESS")
                .content("🎉 CHỐT ĐƠN THÀNH CÔNG! Đã ghi danh học viên vào Lớp học ID: " + request.getClassId() +
                        " với giá: " + request.getFinalPrice() + " VNĐ")
                .createdBy(saleId)
                .build();
        activityRepository.save(activity);

        // 5. Trả về đúng format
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

    private LeadType classifyLead(int totalScore, CrmScoringRule rule) {
        if (totalScore >= rule.getThresholds().getHotMin()) {
            return LeadType.HOT;
        } else if (totalScore >= rule.getThresholds().getWarmMin()) {
            return LeadType.WARM;
        }
        return LeadType.COLD;
    }

    // =========================================================================================
    // HÀM CHUẨN HÓA: ÉP TIẾNG VIỆT CÓ DẤU -> MÃ CODE CHUẨN KHÔNG DẤU (VD: "Khóa Học" -> "#khoa_hoc")
    // =========================================================================================
    private String normalizeTagCode(String name) {
        if (name == null || name.trim().isEmpty()) return "";

        // Lowercase và Xóa dấu tiếng Việt
        String temp = name.trim().toLowerCase();
        temp = Normalizer.normalize(temp, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        temp = pattern.matcher(temp).replaceAll("");
        temp = temp.replace("đ", "d").replace("đ", "d");

        // Giữ lại chữ và số, thay khoảng trắng/kí tự lạ bằng dấu gạch dưới "_"
        temp = temp.replaceAll("[^a-z0-9]+", "_");

        // Cắt bỏ dấu gạch dưới dư thừa ở 2 đầu
        temp = temp.replaceAll("^_|_$", "");

        return "#" + temp;
    }

    // ====================================================================
    // 🚀 API: LẤY DANH SÁCH NHÂN VIÊN SALE
    // ====================================================================
    @Override
    public List<SaleStaffResponseDto> getSalesStaffList() {
        // Lấy danh sách User có Role là Sale (Hoặc Office Admin tùy thiết kế của bạn)
        // Lưu ý: Nếu Role Sale của bạn tên khác (VD: "OFFICE_ADMIN"), hãy đổi lại chữ "SALE" bên dưới nhé.
        List<User> sales = userRepository.findByRoles_Name("OFFICE_STAFF");

        return sales.stream().map(user -> org.example.goalinproject.crm.dto.response.SaleStaffResponseDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName() != null ? user.getFullName() : user.getEmail()) // Fallback lấy email nếu chưa có tên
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

        // Kiểm tra nhân viên Sale mới có tồn tại không
        User newSale = userRepository.findById(newSaleId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên Sale với ID: " + newSaleId));

        // 1. Cập nhật ID Sale mới
        lead.setAssignedTo(newSaleId);
        leadRepository.save(lead);

        // 2. Lấy tên người phụ trách cũ để ghi Log
        String oldSaleName = "Chưa phân công";
        if (oldSaleId != null) {
            oldSaleName = userRepository.findById(oldSaleId)
                    .map(u -> u.getFullName() != null ? u.getFullName() : u.getEmail())
                    .orElse("Sale ID: " + oldSaleId);
        }

        String newSaleName = newSale.getFullName() != null ? newSale.getFullName() : newSale.getEmail();

        // 3. Ghi vết vào Timeline (crm_activities)
        CrmActivity activity = CrmActivity.builder()
                .leadId(lead.getId())
                .activityType("ASSIGNMENT") // Type mới dành cho việc gán
                .content("Quản lý đã thay đổi người phụ trách. Từ [" + oldSaleName + "] chuyển sang [" + newSaleName + "]")
                .createdBy(assignerId)
                .build();
        activityRepository.save(activity);

        // 4. Trả về kết quả
        Map<String, Object> response = new HashMap<>();
        response.put("lead_id", lead.getId());
        response.put("assigned_to", newSaleId);
        response.put("assigned_name", newSaleName);
        response.put("message", "Đã phân công lại khách hàng thành công!");

        return response;
    }

    // ====================================================================
    // 🚀 API: LẤY DANH SÁCH TẤT CẢ LEAD (ĐÃ FIX LỖI NULL)
    // ====================================================================
    @Override
    public List<org.example.goalinproject.crm.dto.response.LeadResponseDto> getAllLeads() {
        List<CrmLead> leads = leadRepository.findAll();

        return leads.stream().map(lead -> {
            // 1. Khởi tạo giá trị mặc định tránh lỗi rỗng trên UI
            String stuName = "Chưa cập nhật";
            String stuEmail = "Chưa có email";

            // 2. Logic truy xuất lấy Tên và Email của học viên thông qua studentId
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

            // 3. Đóng gói vào DTO (bao gồm 2 trường mới)
            return org.example.goalinproject.crm.dto.response.LeadResponseDto.builder()
                    .id(lead.getId())
                    .studentId(lead.getStudentId())
                    .studentName(stuName)      // 🌟 Dữ liệu mới thêm: Tên
                    .studentEmail(stuEmail)    // 🌟 Dữ liệu mới thêm: Email
                    .classId(lead.getClassId())
                    .currentStage(lead.getCurrentStage() != null ? lead.getCurrentStage().name() : "NEW")
                    .totalScore(lead.getTotalScore() != null ? lead.getTotalScore() : 0)
                    .leadType(lead.getLeadType() != null ? lead.getLeadType().name() : "COLD")
                    .assignedTo(lead.getAssignedTo())
                    .createdAt(lead.getCreatedAt() != null ? lead.getCreatedAt().toString() : "")
                    .build();
        }).toList();
    }


}