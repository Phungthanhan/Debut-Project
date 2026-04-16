package org.example.goalinproject.disc.test.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.disc.enums.DiscTargetType;
import org.example.goalinproject.disc.enums.ReportStatus;
import org.example.goalinproject.disc.test.dto.ai.ProfessionalReportContent;
import org.example.goalinproject.disc.test.dto.ai.StudentReportContent;
import org.example.goalinproject.disc.test.dto.ai.UndergraduateReportContent;
import org.example.goalinproject.disc.test.service.DiscAiGenerationService;
import org.example.goalinproject.disc.test.service.GeminiService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiscAiGenerationServiceImpl implements DiscAiGenerationService {

    private final DiscTestAttemptRepository attemptRepository;
    private final DiscDetailedReportRepository reportRepository;
    private final ObjectMapper objectMapper;
    private final GeminiService geminiService;

    // Inject các Repository cần thiết
    private final HollandResultRepository hollandResultRepository;
    private final SurveyResponseRepository surveyResponseRepository;

    private Map<String, Object> getHumanEditTemplate(DiscTargetType type) {
        Map<String, Object> template = new LinkedHashMap<>();
        template.put("executiveSummary", "");

        Map<String, Object> surveyContextAnalysis = new LinkedHashMap<>();
        surveyContextAnalysis.put("coreProblem", "");
        surveyContextAnalysis.put("expertPerspective", "");
        template.put("surveyContextAnalysis", surveyContextAnalysis);

        if (type == DiscTargetType.STUDENT) {
            Map<String, Object> academic = new LinkedHashMap<>();
            academic.put("learningStyle", "");
            academic.put("examPressure", "");
            academic.put("strengthsInSchool", "");
            template.put("academicAndLearning", academic);

            Map<String, Object> social = new LinkedHashMap<>();
            social.put("peerInteraction", "");
            social.put("conflictResolution", "");
            template.put("socialAndCommunication", social);

            Map<String, Object> holland = new LinkedHashMap<>();
            holland.put("hollandAnalysis", "");
            holland.put("topMajors", "");
            holland.put("idealEnvironment", "");
            template.put("hollandCareerMatrix", holland);

            Map<String, Object> parental = new LinkedHashMap<>();
            parental.put("howToUnderstand", "");
            parental.put("howToMotivate", "");
            template.put("parentalGuide", parental);

            Map<String, Object> roadmap = new LinkedHashMap<>();
            roadmap.put("skillsToTrain", "");
            roadmap.put("suggestedActivities", "");
            template.put("actionableRoadmap", roadmap);

        } else if (type == DiscTargetType.UNDERGRADUATE) {
            Map<String, Object> academic = new LinkedHashMap<>();
            academic.put("learningStyle", "");
            academic.put("majorCompatibility", "");
            academic.put("examAndThesisStrategy", "");
            template.put("academicAndMajorFit", academic);

            Map<String, Object> career = new LinkedHashMap<>();
            career.put("internshipFocus", "");
            career.put("idealWorkEnvironment", "");
            career.put("interviewStrengths", "");
            template.put("careerReadiness", career);

            Map<String, Object> social = new LinkedHashMap<>();
            social.put("roleInTeam", "");
            social.put("networkingStyle", "");
            social.put("conflictResolution", "");
            template.put("socialAndTeamwork", social);

            Map<String, Object> personal = new LinkedHashMap<>();
            personal.put("softSkillsToImprove", "");
            personal.put("selfLeadership", "");
            template.put("personalDevelopment", personal);

            Map<String, Object> roadmap = new LinkedHashMap<>();
            roadmap.put("year1_2_Focus", "");
            roadmap.put("year3_4_Focus", "");
            template.put("actionableRoadmap", roadmap);

        } else {
            // PROFESSIONAL
            Map<String, Object> behavioral = new LinkedHashMap<>();
            behavioral.put("workStyle", "");
            behavioral.put("intrinsicMotivation", "");
            template.put("behavioralProfile", behavioral);

            Map<String, Object> leadership = new LinkedHashMap<>();
            leadership.put("leadershipStyle", "");
            leadership.put("influenceAndSales", "");
            leadership.put("officeCommunication", "");
            template.put("leadershipAndCommunication", leadership);

            Map<String, Object> holland = new LinkedHashMap<>();
            holland.put("hollandAnalysis", "");
            holland.put("idealCulture", "");
            holland.put("topRoles", "");
            template.put("hollandCareerMatrix", holland);

            Map<String, Object> blindSpots = new LinkedHashMap<>();
            blindSpots.put("careerBlindSpots", "");
            blindSpots.put("stressTriggers", "");
            template.put("blindSpotsAndRisks", blindSpots);

            Map<String, Object> roadmap = new LinkedHashMap<>();
            roadmap.put("shortTerm30Days", "");
            roadmap.put("longTermGrowth", "");
            template.put("actionableRoadmap", roadmap);
        }

        return template;
    }

    @Override
    @Async
    @Transactional
    public void generateReportAsync(Long attemptId) {
        log.info(">>> BẮT ĐẦU tạo báo cáo AI cho Attempt ID: {}", attemptId);

        DiscDetailedReport report = null;
        DiscTargetType type = null;

        try {
            // 1. Lấy thông tin bài DISC
            DiscTestAttempt attempt = attemptRepository.findById(attemptId).orElseThrow();
            type = attempt.getDiscTest().getTargetType();

            report = reportRepository.findByDiscTestAttemptId(attemptId)
                    .orElseGet(() -> {
                        DiscDetailedReport r = new DiscDetailedReport();
                        r.setDiscTestAttemptId(attempt.getId());
                        return r;
                    });

            report.setStatus(ReportStatus.GENERATING);
            report.setErrorLog(null);
            report.setHumanEditedContent(getHumanEditTemplate(type));
            reportRepository.save(report);

            String hollandCode = null;
            Map<String, Object> surveyAnswers = null;

            // 1. Lấy mã Holland bằng discAttemptId
            if (Boolean.TRUE.equals(attempt.getDiscTest().getHasHollandTest())) {
                Optional<HollandResult> resultOpt = hollandResultRepository.findByDiscAttemptId(attemptId);
                if (resultOpt.isPresent()) {
                    hollandCode = resultOpt.get().getHollandCode();
                }
            }

            // 2. Lấy kết quả Survey bằng discAttemptId
            if (attempt.getDiscTest().getLinkedSurveyId() != null) {
                Optional<SurveyResponse> surveyOpt = surveyResponseRepository.findByDiscAttemptId(attemptId);
                if (surveyOpt.isPresent()) {
                    try {
                        surveyAnswers = objectMapper.readValue(
                                surveyOpt.get().getAnswersJson(),
                                new TypeReference<Map<String, Object>>() {}
                        );
                    } catch (Exception e) {
                        log.warn("Không thể parse JSON Survey: {}", e.getMessage());
                    }
                }
            }

            // 2. Tạo Prompt & Gọi Gemini
            String prompt = buildPrompt(type, attempt.getRawScore(), attempt.getBasicResult(), hollandCode, surveyAnswers);

            log.info("Đang gửi Prompt sang Gemini...");
            String jsonResponse = geminiService.callGemini(prompt);
            log.info("Gemini đã trả lời.");

            // 3. Convert JSON
            Object contentObject;
            if (type == DiscTargetType.STUDENT) {
                contentObject = objectMapper.readValue(jsonResponse, StudentReportContent.class);
            } else if (type == DiscTargetType.UNDERGRADUATE) {
                // [MỚI] Xử lý cho sinh viên
                contentObject = objectMapper.readValue(jsonResponse, UndergraduateReportContent.class);
            } else {
                contentObject = objectMapper.readValue(jsonResponse, ProfessionalReportContent.class);
            }

            // 4. Lưu kết quả
            // 4. Lưu kết quả
            Map<String, Object> finalContent = objectMapper.convertValue(contentObject, Map.class);

            report.setAiGeneratedContent(finalContent);
// THÊM DÒNG NÀY: Ghi đè luôn cái khung rỗng bằng dữ liệu thật của AI
            report.setHumanEditedContent(finalContent);

            report.setCreatedAt(LocalDateTime.now());
            report.setStatus(ReportStatus.PENDING_REVIEW);
            reportRepository.save(report);

            log.info(">>> HOÀN THÀNH quy trình AI cho Attempt ID: {}", attemptId);

        } catch (Exception e) {
            log.error(">>> LỖI trong quá trình chạy AI: ", e);
            if (report != null) {
                report.setStatus(ReportStatus.FAILED);
                report.setErrorLog(e.getMessage());
                reportRepository.save(report);
            }
        }
    }

    private String buildPrompt(DiscTargetType type, Map<String, Object> scores, Map<String, Object> basicResult, String hollandCode, Map<String, Object> surveyAnswers) {
        StringBuilder sb = new StringBuilder();
        sb.append("Bạn là chuyên gia tâm lý học hành vi (DISC) và hướng nghiệp (Holland) hàng đầu. ");
        sb.append("Hãy viết một bản Báo cáo Chuyên sâu (Premium Report) mang tính cá nhân hóa cao.\n\n");

        sb.append("--- DỮ LIỆU KHÁCH HÀNG ---\n");
        sb.append("- Điểm số DISC: ").append(scores).append("\n");
        sb.append("- Nhóm DISC chính: ").append(basicResult.get("dominant")).append("\n");

        if (hollandCode != null && !hollandCode.isEmpty()) {
            sb.append("- Mã Holland (Sở thích nghề nghiệp): ").append(hollandCode).append("\n");
        }

        if (surveyAnswers != null && !surveyAnswers.isEmpty()) {
            sb.append("- Khảo sát vấn đề hiện tại: ").append(surveyAnswers).append("\n");
        }

        sb.append("\n--- YÊU CẦU ĐẦU RA ---\n");
        sb.append("Trả về DUY NHẤT 1 chuỗi JSON hợp lệ, không chứa markdown (```json), không giải thích thêm. Tuân thủ CHÍNH XÁC cấu trúc sau:\n\n");

        if (type == DiscTargetType.STUDENT) {
            sb.append("""
                {
                  "executiveSummary": "Đoạn tổng quan 150 từ, phân tích nhanh sự kết hợp giữa tính cách và sở thích...",
                  "surveyContextAnalysis": {
                      "coreProblem": "Nhận định về khó khăn/mong muốn hiện tại của học sinh...",
                      "expertPerspective": "Góc nhìn chuyên gia để giải quyết vấn đề đó..."
                  },
                  "academicAndLearning": {
                      "learningStyle": "Phong cách tiếp thu và ghi nhớ tối ưu...",
                      "examPressure": "Cách kiểm soát áp lực phòng thi...",
                      "strengthsInSchool": "Thế mạnh nổi trội trong lớp học..."
                  },
                  "socialAndCommunication": {
                      "peerInteraction": "Cách tương tác với bạn bè...",
                      "conflictResolution": "Cách xử lý khi bị tẩy chay hoặc mâu thuẫn..."
                  },
                  "hollandCareerMatrix": {
                      "hollandAnalysis": "Giải mã sở thích nghề nghiệp dựa trên mã Holland...",
                      "topMajors": "Gợi ý Top 3 Khối thi/Ngành học phù hợp nhất (Kết hợp DISC & Holland)...",
                      "idealEnvironment": "Môi trường làm việc tương lai lý tưởng..."
                  },
                  "parentalGuide": {
                      "howToUnderstand": "Cách cha mẹ nên thấu hiểu tính cách của con...",
                      "howToMotivate": "Cách tạo động lực mà không gây áp lực..."
                  },
                  "actionableRoadmap": {
                      "skillsToTrain": "2 kỹ năng mềm cần rèn luyện ngay...",
                      "suggestedActivities": "Gợi ý hoạt động ngoại khóa phù hợp..."
                  }
                }
                """);
        } else if (type == DiscTargetType.UNDERGRADUATE) {
            // [MỚI] Prompt dành riêng cho SINH VIÊN ĐẠI HỌC
            sb.append("""
                {
                  "executiveSummary": "Đoạn tổng quan 150 từ, phân tích tính cách trong bối cảnh môi trường Đại học và chuẩn bị sự nghiệp...",
                  "surveyContextAnalysis": {
                      "coreProblem": "Nhận định về áp lực đồng trang lứa/định hướng/điểm số hiện tại...",
                      "expertPerspective": "Lời khuyên chiến lược để vượt qua..."
                  },
                  "academicAndMajorFit": {
                      "learningStyle": "Phong cách tự học và nghiên cứu tài liệu hiệu quả nhất...",
                      "majorCompatibility": "Đánh giá mức độ phù hợp với ngành học hiện tại dựa trên DISC & Holland...",
                      "examAndThesisStrategy": "Chiến lược ôn thi và làm việc với giảng viên hướng dẫn..."
                  },
                  "careerReadiness": {
                      "internshipFocus": "Gợi ý vị trí thực tập (Internship) phù hợp để bắt đầu...",
                      "idealWorkEnvironment": "Văn hóa công ty phù hợp (Startup năng động hay Tập đoàn quy trình)...",
                      "interviewStrengths": "Điểm 'bán thân' đắt giá nhất khi đi phỏng vấn xin việc..."
                  },
                  "socialAndTeamwork": {
                      "roleInTeam": "Vai trò tự nhiên trong bài tập nhóm (Leader, Idea Maker, hay Executor)...",
                      "networkingStyle": "Cách xây dựng quan hệ với anh chị khóa trên và nhà tuyển dụng...",
                      "conflictResolution": "Cách xử lý 'free-rider' (bạn gánh team) hoặc bất đồng quan điểm..."
                  },
                  "personalDevelopment": {
                      "softSkillsToImprove": "2 kỹ năng mềm sinh tồn cần rèn luyện trước khi ra trường...",
                      "selfLeadership": "Cách tự quản lý bản thân khi sống xa nhà hoặc thiếu giám sát..."
                  },
                  "actionableRoadmap": {
                      "year1_2_Focus": "Trọng tâm cho giai đoạn đầu (Khám phá & Trải nghiệm)...",
                      "year3_4_Focus": "Trọng tâm cho giai đoạn cuối (Chuyên sâu & Kết nối)..."
                  }
                }
                """);
        } else {
            // Cho người đi làm / Chuyên nghiệp
            sb.append("""
                {
                  "executiveSummary": "Đoạn tổng quan 150 từ, phân tích năng lực cốt lõi và phong cách làm việc...",
                  "surveyContextAnalysis": {
                      "coreProblem": "Nhận định về bài toán sự nghiệp/khó khăn công sở hiện tại của họ...",
                      "expertPerspective": "Định hướng giải quyết từ chuyên gia..."
                  },
                  "behavioralProfile": {
                      "workStyle": "Phong cách làm việc và ra quyết định...",
                      "intrinsicMotivation": "Động lực thực sự bên trong (Tiền, quyền lực, hay cống hiến)..."
                  },
                  "leadershipAndCommunication": {
                      "leadershipStyle": "Kiểu dẫn dắt và quản lý team...",
                      "influenceAndSales": "Năng lực thuyết phục và bán hàng...",
                      "officeCommunication": "Cách giao tiếp khéo léo với sếp và đồng nghiệp..."
                  },
                  "hollandCareerMatrix": {
                      "hollandAnalysis": "Giải mã đam mê nghề nghiệp dựa trên mã Holland...",
                      "idealCulture": "Văn hóa doanh nghiệp lý tưởng để không bị burnout...",
                      "topRoles": "Top 3 Vị trí/Vai trò công việc phát huy tối đa tiềm năng..."
                  },
                  "blindSpotsAndRisks": {
                      "careerBlindSpots": "Những thói quen vô thức làm cản trở thăng tiến...",
                      "stressTriggers": "Các yếu tố dễ gây stress và cách phòng tránh..."
                  },
                  "actionableRoadmap": {
                      "shortTerm30Days": "Kế hoạch hành động 30 ngày tới...",
                      "longTermGrowth": "Định hướng phát triển sự nghiệp dài hạn..."
                  }
                }
                """);
        }
        return sb.toString();
    }
}
