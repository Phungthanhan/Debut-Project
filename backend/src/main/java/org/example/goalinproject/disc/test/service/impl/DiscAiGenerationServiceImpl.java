package org.example.goalinproject.disc.test.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.disc.enums.DiscTargetType;
import org.example.goalinproject.disc.enums.ReportStatus;
import org.example.goalinproject.disc.test.dto.ai.ProfessionalReportContent;
import org.example.goalinproject.disc.test.dto.ai.StudentReportContent;
import org.example.goalinproject.disc.test.service.ClientDiscTestService;
import org.example.goalinproject.disc.test.service.DiscAiGenerationService;
import org.example.goalinproject.disc.test.service.GeminiService;
import org.example.goalinproject.entity.DiscDetailedReport;
import org.example.goalinproject.entity.DiscTestAttempt;
import org.example.goalinproject.repository.DiscDetailedReportRepository;
import org.example.goalinproject.repository.DiscTestAttemptRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiscAiGenerationServiceImpl implements DiscAiGenerationService {

    private final DiscTestAttemptRepository attemptRepository;
    private final DiscDetailedReportRepository reportRepository;
    private final ObjectMapper objectMapper;
    private final GeminiService geminiService;      // Service gọi AI
    private final ClientDiscTestService clientDiscTestService; // Service gửi mail

    @Override
    @Async
    @Transactional
    public void generateReportAsync(Long attemptId) {
        log.info(">>> BẮT ĐẦU tạo báo cáo AI cho Attempt ID: {}", attemptId);

        // Khai báo biến report ở ngoài để dùng được trong block catch
        DiscDetailedReport report = null;

        try {
            DiscTestAttempt attempt = attemptRepository.findById(attemptId).orElseThrow();
            DiscTargetType type = attempt.getDiscTest().getTargetType();

            // 1. Tạo hoặc lấy Report đang chờ
            report = reportRepository.findByDiscTestAttemptId(attemptId)
                    .orElseGet(() -> {
                        DiscDetailedReport r = new DiscDetailedReport();
                        r.setDiscTestAttemptId(attempt.getId());
                        return r;
                    });

            // --- [UPDATE 1] BẮT ĐẦU CHẠY ---
            // Cập nhật ngay trạng thái GENERATING và lưu xuống DB
            // Để nếu Admin F5 trang quản lý sẽ thấy đang xoay vòng
            report.setStatus(ReportStatus.GENERATING);
            report.setErrorLog(null); // Xóa log lỗi cũ nếu là retry
            reportRepository.save(report);
            log.info("bay gio in ra trang thai: " + report.getStatus());

            // 2. Tạo Prompt & Gọi Gemini (Mất nhiều thời gian)
            String prompt = buildPrompt(type, attempt.getRawScore(), attempt.getBasicResult());

            log.info("Đang gửi Prompt sang Gemini...");
            String jsonResponse = geminiService.callGemini(prompt);
            log.info("Gemini đã trả lời.");

            // 3. Convert JSON
            Object contentObject;
            if (type == DiscTargetType.STUDENT) {
                contentObject = objectMapper.readValue(jsonResponse, StudentReportContent.class);
            } else {
                contentObject = objectMapper.readValue(jsonResponse, ProfessionalReportContent.class);
            }

            // --- [UPDATE 2] THÀNH CÔNG ---
            // Lưu nội dung và đổi status sang PENDING_REVIEW (Chờ duyệt)
            report.setAiGeneratedContent(objectMapper.convertValue(contentObject, Map.class));
            report.setCreatedAt(LocalDateTime.now());
            report.setStatus(ReportStatus.PENDING_REVIEW); // <--- QUAN TRỌNG
            log.info("bay gio in ra trang thai2: " + report.getStatus());
            reportRepository.save(report);

            // 4. Gửi Email (Có thể để ở đây hoặc sau khi Admin duyệt mới gửi, tùy nghiệp vụ)
            // Hiện tại bạn đang gửi luôn
//            clientDiscTestService.sendReportToEmail(attempt.getUserId(), attemptId);

            log.info(">>> HOÀN THÀNH quy trình AI cho Attempt ID: {}", attemptId);

        } catch (Exception e) {
            log.error(">>> LỖI trong quá trình chạy AI: ", e);

            // --- [UPDATE 3] THẤT BẠI ---
            // Nếu có lỗi (AI sập, parse lỗi...), cập nhật trạng thái FAILED
            if (report != null) {
                report.setStatus(ReportStatus.FAILED);
                report.setErrorLog(e.getMessage()); // Lưu log để debug
                reportRepository.save(report);
            }
        }
    }

    private String buildPrompt(DiscTargetType type, Map<String, Object> scores, Map<String, Object> basicResult) {
        StringBuilder sb = new StringBuilder();
        sb.append("Bạn là chuyên gia tâm lý học hành vi DISC. ");
        sb.append("Điểm số: ").append(scores).append(". ");
        sb.append("Sơ bộ: ").append(basicResult).append(". ");
        sb.append("Yêu cầu: Trả về duy nhất 1 JSON hợp lệ, không giải thích thêm, theo cấu trúc sau: ");

        if (type == DiscTargetType.STUDENT) {
            sb.append("""
                {
                  "overview": "Viết đoạn tổng quan dài khoảng 150 từ, giọng văn khích lệ...",
                  "academicProfile": { 
                      "Phong cách tiếp thu chính": "...", 
                      "Môi trường học tập lý tưởng": "...", 
                      "Nhịp độ học phù hợp": "...",
                      "Cách ghi nhớ hiệu quả": "..."
                  },
                  "naturalCompetence": { "Tư duy nổi trội": "...", "Thế mạnh bẩm sinh": "...", "Điểm dễ bị cản trở": "..." },
                  "motivationAndEmotion": { "Nguồn động lực chính": "...", "Yếu tố gây chán nản": "..." },
                  "communicationStyle": { "Cách thể hiện ý kiến": "...", "Mức độ chủ động": "..." },
                  "growthEnvironment": { "Mức độ kỷ luật phù hợp": "...", "Nhu cầu hỗ trợ": "..." },
                  "careerOrientation": { "Nhóm ngành phù hợp": "...", "Vai trò yêu thích": "..." },
                  "personalRoadmap": { "Kỹ năng cần rèn trước": "...", "Hoạt động nên tham gia": "..." }
                }
                """);
        } else {
            sb.append("""
                {
                  "overview": "Viết đoạn tổng quan chuyên nghiệp dành cho người đi làm...",
                  "professionalBehavior": { "Phong cách làm việc": "...", "Nhịp độ ra quyết định": "..." },
                  "professionalStrengths": { "Giá trị cốt lõi": "...", "Đòn bẩy phát triển": "..." },
                  "careerBlindSpots": { "Thói quen cản trở": "...", "Rủi ro xung đột": "..." },
                  "leadershipStyle": { "Kiểu dẫn dắt": "...", "Cách giao việc": "..." },
                  "officeCommunication": { "Cách thuyết phục": "...", "Cách xử lý mâu thuẫn": "..." },
                  "organizationalPositioning": { "Vai trò phù hợp": "..." },
                  "careerReorientation": { "Nguyên nhân chán việc": "..." }
                }
                """);
        }
        return sb.toString();
    }
}