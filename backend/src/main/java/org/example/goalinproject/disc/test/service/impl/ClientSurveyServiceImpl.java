package org.example.goalinproject.disc.test.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.disc.test.dto.request.SubmitSurveyRequest;
import org.example.goalinproject.disc.test.dto.response.ClientSurveyQuestionDto;
import org.example.goalinproject.disc.test.dto.response.ClientSurveyResponse;
import org.example.goalinproject.disc.test.dto.response.SurveySubmitResponse;
import org.example.goalinproject.disc.test.service.ClientSurveyService;
import org.example.goalinproject.disc.test.service.DiscAiGenerationService;
import org.example.goalinproject.entity.DiscTestAttempt;
import org.example.goalinproject.entity.Survey;
import org.example.goalinproject.entity.SurveyQuestion;
import org.example.goalinproject.entity.SurveyResponse;
import org.example.goalinproject.repository.DiscTestAttemptRepository;
import org.example.goalinproject.repository.SurveyQuestionRepository;
import org.example.goalinproject.repository.SurveyRepository;
import org.example.goalinproject.repository.SurveyResponseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientSurveyServiceImpl implements ClientSurveyService {

    private final SurveyRepository surveyRepository;
    private final SurveyQuestionRepository surveyQuestionRepository;
    private final ObjectMapper objectMapper;
    private final SurveyResponseRepository surveyResponseRepository;
    private final DiscTestAttemptRepository discAttemptRepository;
    private final DiscAiGenerationService aiGenerationService;

    @Override
    public ClientSurveyResponse getSurveyDetail(Long surveyId) {

        // 1. Kiểm tra Survey (Chỉ lấy form đang bật và chưa bị xóa)
        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài khảo sát"));

        if (Boolean.TRUE.equals(survey.getIsDeleted()) || !Boolean.TRUE.equals(survey.getIsActive())) {
            throw new RuntimeException("Bài khảo sát này đã bị khóa hoặc không tồn tại");
        }

        // 2. Lấy danh sách câu hỏi đã được sắp xếp theo orderIndex
        List<SurveyQuestion> questions = surveyQuestionRepository.findBySurveyIdOrderByOrderIndexAsc(surveyId);

        // 3. Map Entity sang DTO Client
        List<ClientSurveyQuestionDto> questionDtos = questions.stream().map(q -> {

            // Dịch ngược chuỗi JSON thành mảng
            List<String> options = null;
            if (q.getOptionsJson() != null && !q.getOptionsJson().isBlank()) {
                try {
                    options = objectMapper.readValue(q.getOptionsJson(), new TypeReference<List<String>>() {});
                } catch (Exception e) {
                    log.error("Lỗi parse JSON options cho câu hỏi {}: {}", q.getId(), e.getMessage());
                }
            }

            return ClientSurveyQuestionDto.builder()
                    .id(q.getId())
                    .type(q.getQuestionType())
                    .text(q.getQuestionText())
                    .options(options)
                    .build();
        }).toList();

        // 4. Trả về Response chuẩn
        return ClientSurveyResponse.builder()
                .surveyId(survey.getId())
                .title(survey.getTitle())
                .questions(questionDtos)
                .build();
    }

    @Override
    @Transactional
    public SurveySubmitResponse submitSurvey(Long userId, Long surveyId, Long discAttemptId, SubmitSurveyRequest request) {

        // 1. Kiểm tra Bài test DISC gốc có hợp lệ không
        DiscTestAttempt discAttempt = discAttemptRepository.findById(discAttemptId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy kết quả DISC"));

        if (!discAttempt.getUserId().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền thao tác trên bài test này");
        }

        // 2. Kiểm tra Idempotent (Chống Spam / F5 nộp nhiều lần)
        Optional<SurveyResponse> existingResponse = surveyResponseRepository.findByDiscAttemptId(discAttemptId);

        if (existingResponse.isEmpty()) {
            // 3. Nếu chưa nộp thì lưu mới vào Database
            try {
                SurveyResponse response = new SurveyResponse();
                response.setSurveyId(surveyId);
                response.setStudentId(userId);
                response.setDiscAttemptId(discAttemptId); // Sợi dây liên kết 3 bài test

                // Nén Map Object thành chuỗi JSON
                String answersJson = objectMapper.writeValueAsString(request.getAnswers());
                response.setAnswersJson(answersJson);

                response.setSubmittedAt(Instant.now());

                surveyResponseRepository.save(response);
            } catch (JsonProcessingException e) {
                log.error("Lỗi parse JSON câu trả lời Survey: ", e);
                throw new RuntimeException("Dữ liệu câu trả lời không hợp lệ");
            }
        }

        // 4. TRIGGER AI GENERATION (GỌI BẤT ĐỒNG BỘ - ASYNC)
        try {
            // ĐÃ BỎ COMMENT VÀ GỌI ĐÚNG TÊN HÀM
            aiGenerationService.generateReportAsync(discAttemptId);
            log.info("Đã trigger AI Generate Report cho Attempt ID: {}", discAttemptId);
        } catch (Exception e) {
            log.error("Không thể trigger AI: {}", e.getMessage());
        }

        // 5. Trả về Next Step cho Frontend
        return SurveySubmitResponse.builder()
                .status("SUCCESS")
                .message("Đã ghi nhận thông tin. Đang tạo báo cáo AI...")
                .nextStep("POLLING_REPORT")
                .build();
    }

}
