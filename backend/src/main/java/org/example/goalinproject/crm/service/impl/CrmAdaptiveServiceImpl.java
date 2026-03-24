package org.example.goalinproject.crm.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.crm.dto.request.AdaptiveEmailDTO;
import org.example.goalinproject.crm.dto.response.DiscSuggestionResponse;
import org.example.goalinproject.repository.CrmTemplateRepository;
import org.example.goalinproject.crm.service.CrmAdaptiveService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.CrmActivityRepository;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.example.goalinproject.repository.DiscResultRepository;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.springframework.stereotype.Service;
import org.example.goalinproject.disc.test.service.GeminiService;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CrmAdaptiveServiceImpl implements CrmAdaptiveService {

    private final CrmTemplateRepository templateRepository;
    private final CrmActivityRepository activityRepository;
    private final CrmLeadRepository leadRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final DiscResultRepository discResultRepository;
    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    // 🌟 SỬ DỤNG SERVICE MỚI DÀNH CHO CRM QUEUE
    private final NotificationFacadeService notificationFacadeService;

    // =========================================================================
    // API 005: GỢI Ý KỊCH BẢN CHO SALE (Không liên quan đến Template, giữ nguyên logic)
    // =========================================================================
    @Override
    public DiscSuggestionResponse getDiscSuggestion(Long leadId) {
        CrmLead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Khách hàng"));

        StudentProfiles profile = studentProfileRepository.findById(lead.getStudentId()).orElse(null);

        if (profile == null) {
            return DiscSuggestionResponse.builder().hasDiscResult(false).build();
        }
        DiscResult discResult = discResultRepository.findLatestResultByUserId(profile.getUser().getId());

        if (discResult == null || discResult.getDominantType() == null) {
            return DiscSuggestionResponse.builder().hasDiscResult(false).build();
        }

        Map<String, Integer> radarScores = Map.of(
                "D", discResult.getDScore() != null ? discResult.getDScore() : 0,
                "I", discResult.getIScore() != null ? discResult.getIScore() : 0,
                "S", discResult.getSScore() != null ? discResult.getSScore() : 0,
                "C", discResult.getCScore() != null ? discResult.getCScore() : 0
        );
        String realType = discResult.getDominantType();

        String prompt = "Tôi có khách hàng mang nhóm tính cách " + realType + " theo chuẩn DISC. " +
                "Hãy phân tích và đưa ra 1 kịch bản tư vấn ngắn gọn cho Sales. " +
                "KẾT QUẢ TRẢ VỀ CHỈ LÀ CHUỖI JSON ĐÚNG ĐỊNH DẠNG SAU: " +
                "{ \"tone\": \"(Câu mô tả giọng văn)\", \"dos\": [\"Nên 1\"], \"donts\": [\"Tránh 1\"] }";

        DiscSuggestionResponse.Suggestion aiSuggestion;
        try {
            String jsonResponse = geminiService.callGemini(prompt);
            aiSuggestion = objectMapper.readValue(jsonResponse, DiscSuggestionResponse.Suggestion.class);
        } catch (Exception e) {
            log.error("Lỗi khi AI phân tích DISC: {}", e.getMessage());
            aiSuggestion = DiscSuggestionResponse.Suggestion.builder()
                    .tone("Trang trọng, chuyên nghiệp")
                    .dos(List.of("Lắng nghe nhu cầu", "Cung cấp giải pháp"))
                    .donts(List.of("Thúc ép khách hàng"))
                    .build();
        }

        return DiscSuggestionResponse.builder()
                .hasDiscResult(true)
                .discType(realType)
                .radarScores(radarScores)
                .suggestion(aiSuggestion)
                .build();
    }

    // =========================================================================
    // API 006: PREVIEW ĐOẠN TIN NHẮN CÁ NHÂN HÓA (Đã sửa luồng)
    // =========================================================================
    @Override
    public AdaptiveEmailDTO.PreviewResponse previewEmail(Long leadId, AdaptiveEmailDTO.PreviewRequest request) {
        // Kiểm tra xem template có tồn tại không
        CrmTemplate template = templateRepository.findById(request.getTemplateId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Template"));

        CrmLead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Khách hàng"));

        StudentProfiles profile = studentProfileRepository.findById(lead.getStudentId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Hồ sơ học viên"));

        String studentName = profile.getFullName();
        DiscResult discResult = discResultRepository.findLatestResultByUserId(profile.getUser().getId());
        String discType = (discResult != null && discResult.getDominantType() != null)
                ? discResult.getDominantType()
                : "Không xác định";

        // 🌟 ĐÃ SỬA: AI chỉ viết 1 đoạn thông điệp ngắn để nhúng vào biến {{ai_message}} của Brevo
        String prompt = "Hãy đóng vai một chuyên gia giáo dục. Viết MỘT đoạn văn ngắn (tối đa 3 câu) " +
                "để truyền động lực học tập cho học viên tên " + studentName + " mang nhóm tính cách " + discType + " (DISC). " +
                "Văn phong phải cực kỳ hợp gu với nhóm " + discType + ". Không dùng HTML. " +
                "KẾT QUẢ TRẢ VỀ LÀ MỘT OBJECT JSON: { \"content\": \"(Đoạn văn của bạn)\" }";

        String adaptiveMessage;
        try {
            String jsonResponse = geminiService.callGemini(prompt);
            JsonNode rootNode = objectMapper.readTree(jsonResponse);
            adaptiveMessage = rootNode.get("content").asText();
        } catch (Exception e) {
            log.error("Lỗi AI viết thông điệp cá nhân hóa: {}", e.getMessage());
            adaptiveMessage = "Goalin rất vui được đồng hành cùng bạn trên chặng đường sắp tới!";
        }

        return AdaptiveEmailDTO.PreviewResponse.builder()
                .appliedDiscType(discType)
                .previewSubject(template.getSubject() != null ? template.getSubject() : "Thông báo từ Goalin")
                .previewContent(adaptiveMessage) // Trả về đoạn văn AI viết để Sale đọc trước
                .build();
    }

    // =========================================================================
    // API 007: GỬI EMAIL THÔNG QUA BREVO TÍCH HỢP AI MESSAGE
    // =========================================================================
    @Override
    @Transactional
    public void sendEmail(Long leadId, AdaptiveEmailDTO.SendRequest request) {
        CrmLead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Khách hàng"));
        StudentProfiles profile = studentProfileRepository.findById(lead.getStudentId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Hồ sơ"));

        User user = profile.getUser();
        if (user == null) throw new RuntimeException("Học viên chưa có tài khoản hệ thống");

        CrmTemplate template = templateRepository.findById(request.getTemplateId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Template"));

        // 1. Lấy thông điệp AI đã viết (Nếu Sale không sửa thì lấy nguyên bản từ hàm preview)
        String aiMessage = request.getCustomContent();
        if (aiMessage == null || aiMessage.isBlank()) {
            AdaptiveEmailDTO.PreviewRequest prevReq = new AdaptiveEmailDTO.PreviewRequest();
            prevReq.setTemplateId(request.getTemplateId());
            aiMessage = previewEmail(leadId, prevReq).getPreviewContent();
        }

        // 2. 🚀 ĐÓNG GÓI BIẾN TRUYỀN SANG BREVO
        Map<String, Object> params = new HashMap<>();
        params.put("student_name", profile.getFullName());
        params.put("ai_message", aiMessage); // Biến này sẽ được Brevo in ra trên giao diện email

        // 3. ĐẨY VÀO QUEUE CHỜ GỬI
        notificationFacadeService.sendCrmEmailNotification(user.getId(), template.getBrevoTemplateId(), params);

        // 4. Ghi Log CRM
        CrmActivity logActivity = CrmActivity.builder()
                .leadId(leadId)
                .activityType("SYSTEM_EMAIL")
                .content("Đã đẩy vào Queue gửi mail (Template: " + template.getName() + "). Nội dung AI: " + aiMessage)
                .createdAt(LocalDateTime.now())
                .build();
        activityRepository.save(logActivity);

        log.info("Đã xử lý xong tác vụ gửi Email Cá nhân hóa cho Lead ID: {}", leadId);
    }

    @Override
    public List<CrmActivity> getActivities(Long leadId) {
        return activityRepository.findByLeadIdOrderByCreatedAtDesc(leadId);
    }
}