package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.AffiliateQuizCategory;
import org.example.goalinproject.entity.AffiliateQuizOption;
import org.example.goalinproject.entity.AffiliateQuizQuestion;
import org.example.goalinproject.lms.dto.request.CreateQuestionBankRequest;
import org.example.goalinproject.lms.dto.response.QuestionBankResponse;
import org.example.goalinproject.lms.dto.response.QuizOptionResponse;
import org.example.goalinproject.lms.service.AffiliateQuestionService;
import org.example.goalinproject.repository.AffiliateQuizCategoryRepository;
import org.example.goalinproject.repository.AffiliateQuizOptionRepository;
import org.example.goalinproject.repository.AffiliateQuizQuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.goalinproject.entity.AffiliateQuiz;
import org.example.goalinproject.lms.dto.response.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.example.goalinproject.lms.dto.response.QuizStartOverallResponse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AffiliateQuestionServiceImpl implements AffiliateQuestionService {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    private final org.example.goalinproject.repository.AffiliateQuizRepository quizRepository;

    private final AffiliateQuizQuestionRepository questionRepository;
    private final AffiliateQuizOptionRepository optionRepository;
    private final AffiliateQuizCategoryRepository categoryRepository;

    // ==========================================
    // 🌟 ĐÃ SỬA LỖI: Cập nhật chữ ký hàm khớp với Interface
    // ==========================================
    @Override
    public List<QuestionBankResponse> getQuestionBank(String level, Long categoryId) {

        // 🌟 THÊM 2 DÒNG NÀY ĐỂ TRÁNH LỖI NULL CỦA POSTGRESQL
        String safeLevel = (level == null) ? "" : level;
        Long safeCategoryId = (categoryId == null) ? 0L : categoryId;

        // Gọi hàm Dynamic Query từ Repository để lọc cực mượt
        // Truyền biến safe vào Repository
        List<AffiliateQuizQuestion> questions = questionRepository.findBankQuestions(safeLevel, safeCategoryId);

        if (questions.isEmpty()) return Collections.emptyList();



        List<Long> questionIds = questions.stream().map(AffiliateQuizQuestion::getId).toList();
        List<AffiliateQuizOption> allOptions = optionRepository.findByQuestionIdIn(questionIds);

        Map<Long, List<QuizOptionResponse>> optionsMap = allOptions.stream()
                .map(o -> QuizOptionResponse.builder()
                        .id(o.getId())
                        .content(o.getContent())
                        .isCorrect(o.getIsCorrect())
                        .questionId(o.getQuestionId())
                        .build())
                .collect(Collectors.groupingBy(QuizOptionResponse::getQuestionId));

        return questions.stream()
                .map(q -> QuestionBankResponse.builder()
                        .id(q.getId())
                        .content(q.getContent())
                        .questionType(q.getQuestionType())
                        .level(q.getLevel())
                        .categoryId(q.getCategoryId()) // 🌟 Bắt buộc có để trả ra Frontend
                        .options(optionsMap.getOrDefault(q.getId(), Collections.emptyList()))
                        .build())
                .toList();
    }

    @Override
    @Transactional
    public void createQuestionInBank(CreateQuestionBankRequest request) {
        // Lưu câu hỏi mới (kèm Chủ đề và Độ khó)
        AffiliateQuizQuestion question = AffiliateQuizQuestion.builder()
                .content(request.getContent())
                .questionType(request.getQuestionType())
                .level(request.getLevel())
                .categoryId(request.getCategoryId()) // 🌟 Bổ sung
                .build();

        question = questionRepository.save(question);

        if (request.getOptions() != null) {
            Long savedQuestionId = question.getId();
            List<AffiliateQuizOption> options = request.getOptions().stream()
                    .map(opt -> AffiliateQuizOption.builder()
                            .questionId(savedQuestionId)
                            .content(opt.getContent())
                            .isCorrect(opt.getIsCorrect() != null ? opt.getIsCorrect() : false)
                            .build())
                    .toList();

            optionRepository.saveAll(options);
        }
    }

    @Override
    @Transactional
    public void updateQuestionInBank(Long id, CreateQuestionBankRequest request) {
        AffiliateQuizQuestion question = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi"));

        // Cập nhật thông tin (kèm Chủ đề và Độ khó)
        question.setContent(request.getContent());
        question.setLevel(request.getLevel());
        question.setQuestionType(request.getQuestionType());
        question.setCategoryId(request.getCategoryId()); // 🌟 Bổ sung
        questionRepository.save(question);

        // Xóa đáp án cũ
        List<org.example.goalinproject.entity.AffiliateQuizOption> oldOptions =
                optionRepository.findByQuestionIdIn(List.of(id));
        if (!oldOptions.isEmpty()) {
            optionRepository.deleteAll(oldOptions);
        }

        // Thêm đáp án mới
        if (request.getOptions() != null) {
            List<org.example.goalinproject.entity.AffiliateQuizOption> newOptions = request.getOptions().stream()
                    .map(opt -> org.example.goalinproject.entity.AffiliateQuizOption.builder()
                            .questionId(id)
                            .content(opt.getContent())
                            .isCorrect(opt.getIsCorrect() != null ? opt.getIsCorrect() : false)
                            .build())
                    .toList();
            optionRepository.saveAll(newOptions);
        }
    }

    // ==========================================
    // 🚀 LƯU Ý: Phần hàm startQuizMapping này TẠM THỜI giữ nguyên
    // để code không lỗi. Chúng ta sẽ làm Thuật toán Hybrid ở API startQuiz
    // trong AffiliateLmsServiceImpl ở bước tiếp theo.
    // ==========================================
    @Override
    public QuizStartOverallResponse startQuizMapping(Long courseId) {
        AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học chưa có bài kiểm tra"));

        Long quizId = quiz.getId();

        List<AffiliateQuizQuestion> questions = questionRepository.findRandomQuestions(10);

        if (questions.isEmpty()) {
            return QuizStartOverallResponse.builder()
                    .quizId(quizId)
                    .timeLimit(quiz.getTimeLimitMinutes())
                    .questions(Collections.emptyList())
                    .build();
        }

        Collections.shuffle(questions);

        List<Long> questionIds = questions.stream().map(AffiliateQuizQuestion::getId).toList();
        List<AffiliateQuizOption> allOptions = optionRepository.findByQuestionIdIn(questionIds);

        Map<Long, List<QuizStartOptionResponse>> optionsMap = allOptions.stream()
                .map(o -> QuizStartOptionResponse.builder()
                        .id(o.getId())
                        .content(o.getContent())
                        .build())
                .collect(Collectors.groupingBy(o -> {
                    return allOptions.stream().filter(opt -> opt.getId().equals(o.getId())).findFirst().get().getQuestionId();
                }));

        List<QuizStartMappingResponse> questionResponses = questions.stream()
                .map(q -> {
                    List<QuizStartOptionResponse> opts = optionsMap.getOrDefault(q.getId(), new ArrayList<>());
                    Collections.shuffle(opts);

                    return QuizStartMappingResponse.builder()
                            .id(q.getId())
                            .content(q.getContent())
                            .questionType(q.getQuestionType())
                            .options(opts)
                            .build();
                })
                .toList();

        return QuizStartOverallResponse.builder()
                .quizId(quizId)
                .timeLimit(quiz.getTimeLimitMinutes())
                .questions(questionResponses)
                .build();
    }

    @Override
    public List<AffiliateQuizCategory> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    @Transactional
    public void deleteQuestion(Long id) {
        AffiliateQuizQuestion question = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi này"));
        optionRepository.deleteByQuestionId(id);
        questionRepository.delete(question);
    }
}