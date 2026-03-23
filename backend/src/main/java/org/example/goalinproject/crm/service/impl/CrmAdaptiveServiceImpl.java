package org.example.goalinproject.crm.service.impl;

import jakarta.mail.internet.MimeMessage;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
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
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.example.goalinproject.disc.test.service.GeminiService;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CrmAdaptiveServiceImpl implements CrmAdaptiveService {
    private final CrmTemplateRepository templateRepository;
    private final CrmActivityRepository activityRepository;
    private final CrmLeadRepository leadRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final DiscResultRepository discResultRepository;
    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;
    private final NotificationFacadeService notificationFacadeService; // Inject service mới vào

    // --- API 005: Gợi ý Kịch bản ---
    @Override
    public DiscSuggestionResponse getDiscSuggestion(Long leadId) {
        CrmLead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Khách hàng"));

        StudentProfiles profile = studentProfileRepository.findById(lead.getStudentId())
                .orElse(null);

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
                "Điểm chi tiết: D=" + radarScores.get("D") + ", I=" + radarScores.get("I") +
                ", S=" + radarScores.get("S") + ", C=" + radarScores.get("C") + ". " +
                "Hãy phân tích và đưa ra 1 kịch bản tư vấn ngắn gọn cho Sales. " +
                "KẾT QUẢ TRẢ VỀ CHỈ LÀ CHUỖI JSON ĐÚNG ĐỊNH DẠNG SAU, KHÔNG GIẢI THÍCH THÊM: " +
                "{ \"tone\": \"(Câu mô tả giọng văn nên dùng)\", \"dos\": [\"Nên làm 1\", \"Nên làm 2\"], \"donts\": [\"Tránh làm 1\", \"Tránh làm 2\"] }";

        DiscSuggestionResponse.Suggestion aiSuggestion;
        try {
            String jsonResponse = geminiService.callGemini(prompt);
            aiSuggestion = objectMapper.readValue(jsonResponse, DiscSuggestionResponse.Suggestion.class);
        } catch (Exception e) {
            System.err.println("Lỗi khi AI phân tích: " + e.getMessage());
            aiSuggestion = DiscSuggestionResponse.Suggestion.builder()
                    .tone("Trang trọng, chuyên nghiệp (Dữ liệu dự phòng lỗi mạng)")
                    .dos(List.of("Lắng nghe nhu cầu", "Cung cấp giải pháp"))
                    .donts(List.of("Nói quá nhiều"))
                    .build();
        }

        return DiscSuggestionResponse.builder()
                .hasDiscResult(true)
                .discType(realType)
                .radarScores(radarScores)
                .suggestion(aiSuggestion) // 🛠️ Dùng Suggestion từ AI
                .build();
    }

    // --- API 006: Preview Email ---
    @Override
    public AdaptiveEmailDTO.PreviewResponse previewEmail(Long leadId, AdaptiveEmailDTO.PreviewRequest request) {
        CrmTemplate template = templateRepository.findById(request.getTemplateId())
                .orElseThrow(() -> new RuntimeException("Template not found"));

        CrmLead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Khách hàng"));

// 2. Tìm Hồ sơ học viên
        StudentProfiles profile = studentProfileRepository.findById(lead.getStudentId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Hồ sơ học viên"));

// 3. Lấy tên thật và điểm DISC thật
        String studentName = profile.getFullName();
        DiscResult discResult = discResultRepository.findLatestResultByUserId(profile.getUser().getId());
        String discType = (discResult != null && discResult.getDominantType() != null)
                ? discResult.getDominantType()
                : "Không xác định";

        // 1. Replace biến cơ bản
        String rawContent = template.getContent().replace("{{fullname}}", studentName);

        // 🛠️ ĐÃ SỬA LẠI PROMPT YÊU CẦU TRẢ VỀ JSON RÕ RÀNG
        String prompt = "Hãy đóng vai một chuyên gia tư vấn. Tôi cần gửi email cho khách hàng tên " + studentName +
                " mang nhóm tính cách " + discType + " (theo hệ thống DISC). " +
                "Đây là nội dung gốc: \"\"\"" + rawContent + "\"\"\". " +
                "Hãy viết lại bức email này sao cho cá nhân hóa và cực kỳ hợp gu tâm lý của nhóm " + discType + ". " +
                "KẾT QUẢ TRẢ VỀ CHỈ LÀ MỘT OBJECT JSON THEO ĐÚNG ĐỊNH DẠNG SAU: " +
                "{ \"content\": \"(Nội dung email đã viết lại, có thể dùng thẻ HTML cơ bản)\" }";

        String adaptiveContent;
        try {
            String jsonResponse = geminiService.callGemini(prompt);

            // 🛠️ BÓC VỎ JSON ĐỂ LẤY CHUỖI TEXT BÊN TRONG THAY VÌ LẤY TOÀN BỘ CỤC JSON
            com.fasterxml.jackson.databind.JsonNode rootNode = objectMapper.readTree(jsonResponse);
            adaptiveContent = rootNode.get("content").asText();

        } catch (Exception e) {
            System.err.println("Lỗi AI viết mail: " + e.getMessage());
            adaptiveContent = rawContent; // Lỗi mạng thì dùng luôn bản gốc
        }

        return AdaptiveEmailDTO.PreviewResponse.builder()
                .appliedDiscType(discType)
                .previewSubject("Cơ hội tuyệt vời dành riêng cho " + studentName + "!")
                .previewContent(adaptiveContent) // 🛠️ Email đã được AI "xào nấu"
                .build();
    }

    // --- API 007: Gửi Email ---
    @Override
    @Transactional
    public void sendEmail(Long leadId, AdaptiveEmailDTO.SendRequest request) {
        // 1. LẤY NỘI DUNG (Giữ nguyên logic preview)
        String finalContent = request.getCustomContent();
        if (finalContent == null || finalContent.isBlank()) {
            AdaptiveEmailDTO.PreviewRequest prevReq = new AdaptiveEmailDTO.PreviewRequest();
            prevReq.setTemplateId(request.getTemplateId());
            finalContent = previewEmail(leadId, prevReq).getPreviewContent();
        }

        // 2. TÌM USER ĐỂ GỬI (Quan trọng: Phải lấy được User ID)
        CrmLead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Khách hàng"));
        StudentProfiles profile = studentProfileRepository.findById(lead.getStudentId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Hồ sơ"));

        // Lấy User Entity từ profile
        User user = profile.getUser();
        if (user == null) throw new RuntimeException("Học viên chưa có tài khoản hệ thống");

        // 3. 🚀 SỬ DỤNG HỆ THỐNG THÔNG BÁO MỚI (THAY THẾ MAIL SENDER CŨ)
        // Chúng ta sử dụng NotificationChannel.WEB_AND_EMAIL để vừa hiện quả chuông vừa gửi mail

        Map<String, Object> params = new HashMap<>();
        params.put("recipientName", profile.getFullName());
        params.put("MESSAGE", finalContent); // Nội dung đã cá nhân hóa
        params.put("TITLE", "Cơ hội tuyệt vời dành riêng cho bạn!");

        notificationFacadeService.sendNotification(
                user.getId(),
                "Thông báo từ GoalIn",
                "Bạn có một email mới về cơ hội học tập.",
                "/enrollment/notifications", // Target khi bấm vào quả chuông
                NotificationType.SYSTEM,      // Hoặc tạo thêm Type riêng cho CRM
                NotificationChannel.WEB_AND_EMAIL,
                params
        );

        // 4. Ghi Log vào Timeline (Giữ nguyên)
        CrmActivity log = CrmActivity.builder()
                .leadId(leadId)
                .activityType("SYSTEM_EMAIL")
                .content("Đã đẩy vào hàng đợi gửi mail tới " + user.getEmail())
                .createdAt(LocalDateTime.now())
                .build();
        activityRepository.save(log);
    }

    @Override
    public List<CrmActivity> getActivities(Long leadId) {
        return activityRepository.findByLeadIdOrderByCreatedAtDesc(leadId);
    }
}
