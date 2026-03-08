package org.example.goalinproject.disc.admin.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.AuditlogService;
import org.example.goalinproject.disc.admin.dto.request.CreateSurveyQuestionRequest;
import org.example.goalinproject.disc.admin.dto.request.CreateSurveyRequest;
import org.example.goalinproject.disc.admin.dto.response.SurveyQuestionResponse;
import org.example.goalinproject.disc.admin.dto.response.SurveyResponse;
import org.example.goalinproject.disc.admin.service.SurveyAdminService;
import org.example.goalinproject.entity.Survey;
import org.example.goalinproject.entity.SurveyQuestion;
import org.example.goalinproject.repository.SurveyQuestionRepository;
import org.example.goalinproject.repository.SurveyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SurveyAdminServiceImpl implements SurveyAdminService {

    private final SurveyRepository surveyRepository;
    private final AuditlogService auditlogService;
    private final SurveyQuestionRepository surveyQuestionRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public SurveyResponse createSurvey(Long currentUserId, CreateSurveyRequest request) {

        // 1. Khởi tạo Entity
        Survey survey = new Survey();
        survey.setTitle(request.getTitle());
        // Mặc định nếu không truyền lên thì cho là false (Tạo nháp)
        survey.setIsActive(request.getIsActive() != null ? request.getIsActive() : false);
        survey.setIsDeleted(false); // Quan trọng: Mặc định chưa bị xóa
        survey.setCreatedAt(Instant.now());

        // 2. Lưu Database
        Survey savedSurvey = surveyRepository.save(survey);

        // 3. Ghi Audit Log
        auditlogService.logAction(currentUserId, "CREATE_SURVEY", "Survey", savedSurvey.getId(), null, savedSurvey);

        // 4. Map Entity -> DTO trả về
        return SurveyResponse.builder()
                .id(savedSurvey.getId())
                .title(savedSurvey.getTitle())
                .isActive(savedSurvey.getIsActive())
                .createdAt(savedSurvey.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public SurveyQuestionResponse addQuestionToSurvey(Long currentUserId, Long surveyId, CreateSurveyQuestionRequest request) {

        // 1. Kiểm tra Survey có tồn tại không
        if (!surveyRepository.existsById(surveyId)) {
            throw new RuntimeException("Không tìm thấy Survey với ID: " + surveyId);
        }

        // 2. Validate logic: Nếu là câu hỏi chọn đáp án thì phải có options
        if (!"TEXT".equals(request.getQuestionType()) &&
                (request.getOptionsJson() == null || request.getOptionsJson().isEmpty())) {
            throw new RuntimeException("Câu hỏi trắc nghiệm bắt buộc phải có danh sách đáp án (optionsJson)");
        }

        // 3. Khởi tạo Entity
        SurveyQuestion question = new SurveyQuestion();
        question.setSurveyId(surveyId);
        question.setQuestionText(request.getQuestionText());
        question.setQuestionType(request.getQuestionType());
        question.setOrderIndex(request.getOrderIndex() != null ? request.getOrderIndex() : 0);

        // 4. Chuyển List<String> thành JSON String (để lưu vào cột JSONB)
        try {
            if (request.getOptionsJson() != null && !request.getOptionsJson().isEmpty()) {
                question.setOptionsJson(objectMapper.writeValueAsString(request.getOptionsJson()));
            } else {
                question.setOptionsJson(null);
            }
        } catch (JsonProcessingException e) {
            log.error("Lỗi parse danh sách options sang JSON: ", e);
            throw new RuntimeException("Dữ liệu danh sách đáp án không hợp lệ");
        }

        // 5. Lưu vào Database
        SurveyQuestion savedQuestion = surveyQuestionRepository.save(question);

        // 6. Ghi Audit Log
        auditlogService.logAction(currentUserId, "ADD_SURVEY_QUESTION", "SurveyQuestion", savedQuestion.getId(), null, savedQuestion);

        // 7. Map sang DTO trả về
        return SurveyQuestionResponse.builder()
                .id(savedQuestion.getId())
                .surveyId(savedQuestion.getSurveyId())
                .questionText(savedQuestion.getQuestionText())
                .questionType(savedQuestion.getQuestionType())
                .orderIndex(savedQuestion.getOrderIndex())
                .optionsJson(request.getOptionsJson()) // Trả về mảng gốc từ request
                .build();
    }

    @Override
    public List<SurveyQuestionResponse> getSurveyQuestions(Long surveyId) {

        // 1. Kiểm tra Survey có tồn tại không
        if (!surveyRepository.existsById(surveyId)) {
            throw new RuntimeException("Không tìm thấy Survey với ID: " + surveyId);
        }

        // 2. Lấy danh sách câu hỏi từ Database (Đã có sẵn hàm order theo Index ở bài trước)
        List<SurveyQuestion> questions = surveyQuestionRepository.findBySurveyIdOrderByOrderIndexAsc(surveyId);

        // 3. Map Entity -> DTO Response
        return questions.stream().map(q -> {

            // Dịch ngược chuỗi JSON trong DB thành List<String>
            List<String> options = null;
            if (q.getOptionsJson() != null && !q.getOptionsJson().isBlank()) {
                try {
                    options = objectMapper.readValue(q.getOptionsJson(), new TypeReference<List<String>>() {});
                } catch (Exception e) {
                    log.error("Lỗi khi parse cấu trúc optionsJson ở câu hỏi ID {}: {}", q.getId(), e.getMessage());
                }
            }

            return SurveyQuestionResponse.builder()
                    .id(q.getId())
                    .surveyId(q.getSurveyId())
                    .questionText(q.getQuestionText())
                    .questionType(q.getQuestionType())
                    .orderIndex(q.getOrderIndex())
                    .optionsJson(options) // Gắn mảng vào DTO
                    .build();
        }).toList();
    }

    @Override
    public List<SurveyResponse> getAllSurveys() {
        // Lấy tất cả từ DB (bạn có thể đổi thành findByOrderByCreatedAtDesc để cái mới nhất lên đầu)
        List<Survey> surveys = surveyRepository.findAll();

        // Map từ Entity sang DTO
        return surveys.stream()
                .map(survey -> SurveyResponse.builder()
                        .id(survey.getId())
                        .title(survey.getTitle())
                        .isActive(survey.getIsActive())
                        .createdAt(survey.getCreatedAt())
                        // Nếu có thêm các trường khác thì bạn map thêm ở đây
                        .build())
                .toList(); // (Hoặc dùng .collect(Collectors.toList()) nếu xài Java cũ)
    }

    @Override
    @Transactional
    public SurveyQuestionResponse updateQuestion(Long userId, Long surveyId, Long questionId, CreateSurveyQuestionRequest request) {

        // 1. Kiểm tra câu hỏi có tồn tại và thuộc về Survey này không
        SurveyQuestion question = surveyQuestionRepository.findById(questionId)
                .filter(q -> q.getSurveyId().equals(surveyId))
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi hoặc không thuộc Form khảo sát này"));

        // 2. Cập nhật các trường thông tin cơ bản
        question.setQuestionText(request.getQuestionText());
        question.setQuestionType(request.getQuestionType());

        if (request.getOrderIndex() != null) {
            question.setOrderIndex(request.getOrderIndex());
        }

        // 3. Xử lý logic chuyển List<String> sang String (JSON)
        try {
            if (request.getOptionsJson() != null && !request.getOptionsJson().isEmpty()) {
                // Chuyển List thành chuỗi JSON: ["A", "B", "C"]
                String jsonString = objectMapper.writeValueAsString(request.getOptionsJson());
                question.setOptionsJson(jsonString);
            } else {
                question.setOptionsJson(null);
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Lỗi định dạng dữ liệu đáp án (JSON)", e);
        }

        // 4. Lưu vào Database
        question = surveyQuestionRepository.save(question);

        // 5. Build DTO trả về cho Frontend
        return SurveyQuestionResponse.builder()
                .id(question.getId())
                .questionText(question.getQuestionText())
                .questionType(question.getQuestionType())
                .optionsJson(request.getOptionsJson()) // Trả thẳng List về cho FE
                .build();
    }

    @Override
    @Transactional
    public void deleteQuestion(Long surveyId, Long questionId) {

        // Kiểm tra câu hỏi có tồn tại và thuộc về Survey này không
        SurveyQuestion question = surveyQuestionRepository.findById(questionId)
                .filter(q -> q.getSurveyId().equals(surveyId))
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi hoặc không thuộc Form khảo sát này"));

        // Xóa câu hỏi
        surveyQuestionRepository.delete(question);
    }

    @Override
    @Transactional
    public void updateSurveyStatus(Long surveyId, Boolean isActive) {
        // 1. Tìm Survey theo ID
        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Form khảo sát (Survey) này"));

        // 2. Cập nhật trạng thái
        survey.setIsActive(isActive);

        // 3. Lưu xuống Database
        surveyRepository.save(survey);
    }
}
