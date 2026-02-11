package org.example.goalinproject.class_preparation.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.class_preparation.dto.request.AIAdvisorRequest;
import org.example.goalinproject.class_preparation.dto.response.AIAdvisorResponse;
import org.example.goalinproject.class_preparation.dto.response.ClassInsightResponse;
import org.example.goalinproject.class_preparation.service.AIAdvisorService;
import org.example.goalinproject.disc.test.service.GeminiService; // Tái sử dụng Service cũ
import org.example.goalinproject.entity.ClassPreparationLog;
import org.example.goalinproject.repository.ClassPreparationLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIAdvisorServiceImpl implements AIAdvisorService {

    private final GeminiService geminiService;
    private final ClassPreparationLogRepository logRepository;

    @Override
    @Transactional
    public AIAdvisorResponse getAdvice(Long classId, Long coachingSessionId, ClassInsightResponse insights, AIAdvisorRequest request) {

        // 1. Tạo Checksum (Dấu vân tay dữ liệu)
        String checksumInput = buildChecksumString(insights, request);
        String checksum = hashString(checksumInput);

        // 2. Kiểm tra Cache trong DB
        // [MỚI] Chỉ kiểm tra cache nếu KHÔNG PHẢI là yêu cầu Force Update
        boolean isForceUpdate = Boolean.TRUE.equals(request.getForceUpdate());

        if (!isForceUpdate) {
            Optional<ClassPreparationLog> cachedLog = Optional.empty();
            if (classId != null) {
                // Nên lấy bản ghi mới nhất (Top 1 by Order By GeneratedAt Desc)
                cachedLog = logRepository.findFirstByClassIdAndDataChecksumOrderByGeneratedAtDesc(classId, checksum);
            } else if (coachingSessionId != null) {
                cachedLog = logRepository.findFirstByCoachingSessionIdAndDataChecksumOrderByGeneratedAtDesc(coachingSessionId, checksum);
            }

            // Nếu có cache -> Trả về ngay
            if (cachedLog.isPresent()) {
                log.info(">>> AI ADVISOR: Hit Cache (Checksum: {})", checksum);
                return AIAdvisorResponse.builder()
                        .suggestionContent(cachedLog.get().getAiSuggestionContent())
                        .isCached(true)
                        .build();
            }
        } else {
            log.info(">>> AI ADVISOR: Force Update requested. Ignoring cache.");
        }

        // 3. Gọi Gemini (Tốn tiền)
        log.info(">>> AI ADVISOR: Calling Gemini...");
        String prompt = buildPrompt(insights, request);
        String aiContent = geminiService.callGemini(prompt);

        // 4. Lưu Cache mới vào DB
        ClassPreparationLog newLog = new ClassPreparationLog();
        newLog.setClassId(classId);
        newLog.setCoachingSessionId(coachingSessionId);
        newLog.setDataChecksum(checksum);
        newLog.setAiSuggestionContent(aiContent);
        newLog.setGeneratedAt(LocalDateTime.now());

        logRepository.save(newLog);

        return AIAdvisorResponse.builder()
                .suggestionContent(aiContent)
                .isCached(false)
                .build();
    }

    // --- PRIVATE HELPERS ---

    // --- 1. BUILD PROMPT (CẬP NHẬT) ---
    private String buildPrompt(ClassInsightResponse data, AIAdvisorRequest request) {
        StringBuilder sb = new StringBuilder();
        sb.append("Bạn là chuyên gia tư vấn giáo dục và tâm lý hành vi (DISC Expert). ");
        sb.append("Dựa vào thông tin lớp học và nội dung khóa học dưới đây, hãy đưa ra chiến thuật giảng dạy ngắn gọn, súc tích (dưới 400 từ).\n\n");

        sb.append("--- DỮ LIỆU LỚP HỌC ---\n");
        sb.append("- Loại hình: ").append(data.getClassInfo().getType()).append("\n");
        // [QUAN TRỌNG] Field này giờ đã chứa cả Mô tả Service (được gộp ở ServiceImpl)
        sb.append("- Nội dung/Chủ đề: ").append(data.getClassInfo().getSessionTopic()).append("\n");
        sb.append("- Sĩ số: ").append(data.getDemographics().getTotalParticipants()).append("\n");

        if (data.getPsychometricStats() != null) {
            sb.append("- DISC Chủ đạo: Nhóm ").append(data.getPsychometricStats().getDominantDisc()).append("\n");
            sb.append("- Phân bố DISC: ").append(data.getPsychometricStats().getDiscDistribution()).append("\n");
        }

        if (data.getDemographics() != null) {
            sb.append("- Phân bố Độ tuổi/Lớp: ").append(data.getDemographics().getGradeDistribution()).append("\n");
        }

        if (data.getCoachingHealth() != null) {
            sb.append("- Điểm tâm trạng (Mood): ").append(data.getCoachingHealth().getAvgMoodScore()).append("/10\n");
        }

        sb.append("\n--- YÊU CẦU CỤ THỂ ---\n");
        // [LOGIC MỚI] Xử lý khi không có câu hỏi
        if (request.getFocusProblem() != null && !request.getFocusProblem().isBlank()) {
            sb.append("Vấn đề trọng tâm: \"").append(request.getFocusProblem()).append("\"\n");
        } else {
            // Tự động thêm câu này nếu frontend không gửi gì
            sb.append("Vấn đề trọng tâm: Hãy phân tích tổng quan điểm mạnh, điểm yếu của lớp và đưa ra chiến thuật cân bằng nhất.\n");
        }
        String tone = (request.getTone() != null) ? request.getTone() : "Chuyên nghiệp, Sư phạm, Ngắn gọn";
        sb.append("Tone giọng: ").append(tone).append("\n");
        sb.append("\n--- CẤU TRÚC TRẢ LỜI (BẮT BUỘC JSON) ---\n");
        sb.append("Hãy đóng vai một chuyên gia giáo dục và trả về kết quả dưới dạng JSON thuần túy (không có markdown ```json ở đầu/cuối), theo cấu trúc sau:\n");
        sb.append("{\n");
        sb.append("  \"insight\": \"Nhận định ngắn gọn (tối đa 2 câu) về không khí lớp học dựa trên DISC và Nội dung bài học.\",\n");
        sb.append("  \"strategy\": [\"Gạch đầu dòng 1: Phương pháp truyền đạt phù hợp với nội dung khóa học\", \"Gạch đầu dòng 2: Cách tương tác với nhóm DISC chủ đạo\"],\n");
        sb.append("  \"action\": \"Một hành động Ice-breaker hoặc câu hỏi Coaching cụ thể liên quan đến bài học.\"\n");
        sb.append("}\n");

        return sb.toString();
    }

    // Tạo chuỗi đại diện cho dữ liệu đầu vào để so sánh cache
    private String buildChecksumString(ClassInsightResponse data, AIAdvisorRequest request) {
        StringBuilder sb = new StringBuilder();
        // ID lớp + Số lượng học sinh + Nhóm tính cách chủ đạo
        sb.append(data.getClassInfo().getId()).append("-");
        sb.append(data.getDemographics().getTotalParticipants()).append("-");

        if (data.getPsychometricStats() != null) {
            sb.append(data.getPsychometricStats().getDominantDisc()).append("-");
        }

        // Cộng thêm request của User (Nếu user đổi câu hỏi thì phải gen lại)
        if (request.getFocusProblem() != null) sb.append(request.getFocusProblem()).append("-");
        if (request.getTone() != null) sb.append(request.getTone());

        return sb.toString();
    }

    // Hàm băm MD5 đơn giản
    private String hashString(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashInBytes = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashInBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            // Fallback nếu lỗi (ít khi xảy ra)
            return String.valueOf(input.hashCode());
        }
    }
}
