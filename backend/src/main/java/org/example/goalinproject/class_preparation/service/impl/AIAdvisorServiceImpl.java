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

//    private String buildPrompt(ClassInsightResponse data, AIAdvisorRequest request) {
//
//        // === NHÁNH 1: COACHING 1-1 ===
//        if ("COACHING_1_1".equalsIgnoreCase(data.getClassInfo().getType())) {
//
//            StringBuilder sb = new StringBuilder();
//
//            sb.append("Bạn là chuyên gia tâm lý hành vi và cố vấn giáo dục. ");
//            sb.append("Hãy đưa ra gợi ý NGẮN GỌN (dưới 200 từ) cho Coach về cách tiếp cận học viên.\n\n");
//
//            sb.append("--- THÔNG TIN HỌC VIÊN ---\n");
//
//            if (data.getStudentContext() != null) {
//                sb.append("- Tên học viên: ")
//                        .append(data.getStudentContext().getStudentName())
//                        .append("\n");
//
//                sb.append("- DISC: ")
//                        .append(data.getStudentContext().getDiscType())
//                        .append("\n");
//
//                sb.append("- Holland: ")
//                        .append(data.getStudentContext().getHollandCode())
//                        .append("\n");
//            }
//
//            sb.append("- Chủ đề buổi học: ")
//                    .append(data.getClassInfo().getSessionTopic())
//                    .append("\n");
//
//            if (request.getFocusProblem() != null && !request.getFocusProblem().isBlank()) {
//                sb.append("- Vấn đề Coach quan tâm: ")
//                        .append(request.getFocusProblem())
//                        .append("\n");
//            }
//
//            sb.append("\n--- YÊU CẦU OUTPUT (JSON THUẦN) ---\n");
//            sb.append("{\n");
//            sb.append("  \"insight\": \"Nhận định ngắn gọn về học viên\",\n");
//            sb.append("  \"strategy\": [\n");
//            sb.append("    \"Cách giao tiếp phù hợp với DISC\",\n");
//            sb.append("    \"Cách khai thác động lực từ Holland\"\n");
//            sb.append("  ],\n");
//            sb.append("  \"action\": \"Một câu hỏi coaching cụ thể nên dùng\"\n");
//            sb.append("}");
//
//            return sb.toString();
//        }
//
//        // === NHÁNH 2: LỚP HỌC BÌNH THƯỜNG ===
//        StringBuilder sb = new StringBuilder();
//
//        sb.append("Bạn là chuyên gia tư vấn giáo dục và tâm lý hành vi (DISC Expert). ");
//        sb.append("Hãy đưa ra chiến thuật giảng dạy NGẮN GỌN (dưới 400 từ).\n\n");
//
//        sb.append("--- DỮ LIỆU LỚP HỌC ---\n");
//
//        sb.append("- Loại hình: ")
//                .append(data.getClassInfo().getType())
//                .append("\n");
//
//        sb.append("- Nội dung/Chủ đề: ")
//                .append(data.getClassInfo().getSessionTopic())
//                .append("\n");
//
//        if (data.getDemographics() != null) {
//            sb.append("- Sĩ số: ")
//                    .append(data.getDemographics().getTotalParticipants())
//                    .append("\n");
//
//            sb.append("- Phân bố độ tuổi/lớp: ")
//                    .append(data.getDemographics().getGradeDistribution())
//                    .append("\n");
//        }
//
//        if (data.getPsychometricStats() != null) {
//            sb.append("- DISC chủ đạo: Nhóm ")
//                    .append(data.getPsychometricStats().getDominantDisc())
//                    .append("\n");
//
//            sb.append("- Phân bố DISC: ")
//                    .append(data.getPsychometricStats().getDiscDistribution())
//                    .append("\n");
//        }
//
//        if (data.getCoachingHealth() != null) {
//            sb.append("- Điểm tâm trạng trung bình: ")
//                    .append(data.getCoachingHealth().getAvgMoodScore())
//                    .append("/10\n");
//        }
//
//        sb.append("\n--- YÊU CẦU CỤ THỂ ---\n");
//
//        if (request.getFocusProblem() != null && !request.getFocusProblem().isBlank()) {
//            sb.append("Vấn đề trọng tâm: ")
//                    .append(request.getFocusProblem())
//                    .append("\n");
//        } else {
//            sb.append("Vấn đề trọng tâm: Phân tích điểm mạnh và điểm yếu của lớp.\n");
//        }
//
//        String tone = (request.getTone() != null)
//                ? request.getTone()
//                : "Chuyên nghiệp, sư phạm, ngắn gọn";
//
//        sb.append("Tone giọng: ").append(tone).append("\n");
//
//        sb.append("\n--- YÊU CẦU OUTPUT (JSON THUẦN) ---\n");
//
//        sb.append("{\n");
//        sb.append("  \"insight\": \"Nhận định ngắn gọn về lớp học\",\n");
//        sb.append("  \"strategy\": [\n");
//        sb.append("    \"Chiến thuật giảng dạy phù hợp\",\n");
//        sb.append("    \"Cách tương tác với DISC chủ đạo\"\n");
//        sb.append("  ],\n");
//        sb.append("  \"action\": \"Một ice-breaker hoặc câu hỏi coaching phù hợp\"\n");
//        sb.append("}");
//
//        return sb.toString();
//    }
    // --- PRIVATE HELPERS ---

    private String buildPrompt(ClassInsightResponse data, AIAdvisorRequest request) {

        // === NHÁNH 1: COACHING 1-1 ===
        log.info(">>> AI ADVISOR: Building prompt...{}", data.getClassInfo().getType());
        if ("COACHING_1_1".equals(data.getClassInfo().getType())) {

            StringBuilder sb = new StringBuilder();

            sb.append("Bạn là chuyên gia tâm lý hành vi và cố vấn giáo dục. ");
            sb.append("Hãy đưa ra gợi ý NGẮN GỌN (dưới 200 từ) cho Coach về cách tiếp cận học viên.\n\n");

            sb.append("--- THÔNG TIN HỌC VIÊN ---\n");

            if (data.getStudentContext() != null) {
                sb.append("- Tên học viên: ")
                        .append(data.getStudentContext().getStudentName())
                        .append("\n");

                sb.append("- DISC: ")
                        .append(data.getStudentContext().getDiscType())
                        .append("\n");

                sb.append("- Holland: ")
                        .append(data.getStudentContext().getHollandCode())
                        .append("\n");
            }

            sb.append("- Chủ đề buổi học: ")
                    .append(data.getClassInfo().getSessionTopic())
                    .append("\n");

            if (request.getFocusProblem() != null && !request.getFocusProblem().isBlank()) {
                sb.append("- Vấn đề Coach quan tâm: ")
                        .append(request.getFocusProblem())
                        .append("\n");
            }

            // 🔥 FIX MISMATCH TẠI ĐÂY: Đổi key cho khớp với Frontend
            sb.append("\n--- YÊU CẦU OUTPUT (JSON THUẦN) ---\n");
            sb.append("{\n");
            sb.append("  \"approach\": \"Cách bắt chuyện và xây dựng niềm tin dựa trên DISC\",\n");
            sb.append("  \"communication_tips\": [\n");
            sb.append("    \"Mẹo giao tiếp phù hợp với DISC\",\n");
            sb.append("    \"Cách khai thác động lực từ Holland\"\n");
            sb.append("  ],\n");
            sb.append("  \"things_to_avoid\": [\n");
            sb.append("    \"Điều cấm kỵ thứ 1 với nhóm tính cách này\",\n");
            sb.append("    \"Điều cấm kỵ thứ 2 với nhóm tính cách này\"\n");
            sb.append("  ]\n");
            sb.append("}");

            return sb.toString();
        }

        // === NHÁNH 2: LỚP HỌC BÌNH THƯỜNG (Giữ nguyên) ===
        StringBuilder sb = new StringBuilder();

        sb.append("Bạn là chuyên gia tư vấn giáo dục và tâm lý hành vi (DISC Expert). ");
        sb.append("Hãy đưa ra chiến thuật giảng dạy NGẮN GỌN (dưới 400 từ).\n\n");

        sb.append("--- DỮ LIỆU LỚP HỌC ---\n");

        sb.append("- Loại hình: ")
                .append(data.getClassInfo().getType())
                .append("\n");

        sb.append("- Nội dung/Chủ đề: ")
                .append(data.getClassInfo().getSessionTopic())
                .append("\n");

        if (data.getDemographics() != null) {
            sb.append("- Sĩ số: ")
                    .append(data.getDemographics().getTotalParticipants())
                    .append("\n");

            sb.append("- Phân bố độ tuổi/lớp: ")
                    .append(data.getDemographics().getGradeDistribution())
                    .append("\n");
        }

        if (data.getPsychometricStats() != null) {
            sb.append("- DISC chủ đạo: Nhóm ")
                    .append(data.getPsychometricStats().getDominantDisc())
                    .append("\n");

            sb.append("- Phân bố DISC: ")
                    .append(data.getPsychometricStats().getDiscDistribution())
                    .append("\n");
        }

        if (data.getCoachingHealth() != null) {
            sb.append("- Điểm tâm trạng trung bình: ")
                    .append(data.getCoachingHealth().getAvgMoodScore())
                    .append("/10\n");
        }

        sb.append("\n--- YÊU CẦU CỤ THỂ ---\n");

        if (request.getFocusProblem() != null && !request.getFocusProblem().isBlank()) {
            sb.append("Vấn đề trọng tâm: ")
                    .append(request.getFocusProblem())
                    .append("\n");
        } else {
            sb.append("Vấn đề trọng tâm: Phân tích điểm mạnh và điểm yếu của lớp.\n");
        }

        String tone = (request.getTone() != null)
                ? request.getTone()
                : "Chuyên nghiệp, sư phạm, ngắn gọn";

        sb.append("Tone giọng: ").append(tone).append("\n");

        sb.append("\n--- YÊU CẦU OUTPUT (JSON THUẦN) ---\n");

        sb.append("{\n");
        sb.append("  \"insight\": \"Nhận định ngắn gọn về lớp học\",\n");
        sb.append("  \"strategy\": [\n");
        sb.append("    \"Chiến thuật giảng dạy phù hợp\",\n");
        sb.append("    \"Cách tương tác với DISC chủ đạo\"\n");
        sb.append("  ],\n");
        sb.append("  \"action\": \"Một ice-breaker hoặc câu hỏi coaching phù hợp\"\n");
        sb.append("}");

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
