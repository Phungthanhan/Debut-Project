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
    private JdbcTemplate jdbcTemplate; // Dùng JDBC cho nhanh vì code cũ không có Repo cho bảng mapping
    private final org.example.goalinproject.repository.AffiliateQuizRepository quizRepository;

    private final AffiliateQuizQuestionRepository questionRepository;
    private final AffiliateQuizOptionRepository optionRepository;
    // 🌟 Nhớ inject Repository này vào class nhé
    private final AffiliateQuizCategoryRepository categoryRepository;

    @Override
    public List<QuestionBankResponse> getQuestionBank(String level) {
        // 1. Lấy các câu hỏi độc lập trong kho
        List<AffiliateQuizQuestion> questions;

        if (level == null || level.trim().isEmpty()) {
            questions = questionRepository.findByQuizIdIsNull(); // Không truyền level
        } else {
            questions = questionRepository.findByQuizIdIsNullAndLevel(level); // Có truyền level
        }

        if (questions.isEmpty()) return Collections.emptyList();

        // 2. Lấy toàn bộ đáp án của các câu hỏi này (Chống lỗi N+1 Query)
        List<Long> questionIds = questions.stream().map(AffiliateQuizQuestion::getId).toList();
        List<AffiliateQuizOption> allOptions = optionRepository.findByQuestionIdIn(questionIds);

        // 3. Gom nhóm đáp án theo ID câu hỏi
        Map<Long, List<QuizOptionResponse>> optionsMap = allOptions.stream()
                .map(o -> QuizOptionResponse.builder()
                        .id(o.getId())
                        .content(o.getContent())
                        .isCorrect(o.getIsCorrect())
                        .questionId(o.getQuestionId())
                        .build())
                .collect(Collectors.groupingBy(QuizOptionResponse::getQuestionId));

        // 4. Map sang Response
        return questions.stream()
                .map(q -> QuestionBankResponse.builder()
                        .id(q.getId())
                        .content(q.getContent())
                        .questionType(q.getQuestionType())
                        .level(q.getLevel())
                        .options(optionsMap.getOrDefault(q.getId(), Collections.emptyList()))

                        .build())
                .toList();
    }

    @Override
    @Transactional
    public void createQuestionInBank(CreateQuestionBankRequest request) {
        // 1. Lưu câu hỏi (quizId để NULL tự động do không set)
        AffiliateQuizQuestion question = AffiliateQuizQuestion.builder()
                .content(request.getContent())
                .questionType(request.getQuestionType())
                .level(request.getLevel())

                .build();

        question = questionRepository.save(question);

        // 2. Lưu danh sách đáp án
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
        // 1. Tìm câu hỏi cũ
        AffiliateQuizQuestion question = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi"));

        // 2. Cập nhật thông tin cơ bản
        question.setContent(request.getContent());
        question.setLevel(request.getLevel());
        question.setQuestionType(request.getQuestionType());
        questionRepository.save(question);


        // 3. Xóa toàn bộ đáp án cũ
        List<org.example.goalinproject.entity.AffiliateQuizOption> oldOptions =
                optionRepository.findByQuestionIdIn(List.of(id));
        if (!oldOptions.isEmpty()) {
            optionRepository.deleteAll(oldOptions);
        }

        // 4. Thêm lại danh sách đáp án mới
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

//    @Override
//    public QuizStartOverallResponse startQuizMapping(Long courseId) {
//        // 1. Tìm thông tin Quiz dính với khóa học để lấy thời gian thi
//        AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
//                .orElseThrow(() -> new RuntimeException("Khóa học chưa có bài kiểm tra"));
//
//        Long quizId = quiz.getId();
//
//        // ==========================================
//        // 🌟 LOGIC BỐC ĐỀ NGẪU NHIÊN SIÊU CẤP Ở ĐÂY
//        // ==========================================
//        List<AffiliateQuizQuestion> questions = new ArrayList<>();
//
//        // Kịch bản: Lấy 5 câu Marketing và 5 câu Quản trị
//        // (Nếu Database của bạn chưa có category, hãy tạm dùng hàm findRandomQuestions(10) nhé)
//
//        List<AffiliateQuizQuestion> mktQuestions = questionRepository.findRandomQuestionsByCategory("MARKETING", 5);
//        List<AffiliateQuizQuestion> mgmtQuestions = questionRepository.findRandomQuestionsByCategory("QUAN_TRI", 5);
//
//        questions.addAll(mktQuestions);
//        questions.addAll(mgmtQuestions);
//
//        // Nếu tổng số câu hỏi lôi ra được bằng 0 (kho trống)
//        if (questions.isEmpty()) {
//            return QuizStartOverallResponse.builder()
//                    .quizId(quizId)
//                    .timeLimit(quiz.getTimeLimitMinutes())
//                    .questions(Collections.emptyList())
//                    .build();
//        }
//
//        // 🌟 Xáo trộn vị trí câu hỏi 1 lần nữa để Marketing và Quản trị không bị chia nửa trên/dưới
//        Collections.shuffle(questions);
//
//        // Lấy danh sách ID câu hỏi vừa bốc được
//        List<Long> questionIds = questions.stream().map(AffiliateQuizQuestion::getId).toList();
//
//        // 2. Lấy toàn bộ đáp án của các câu hỏi này
//        List<AffiliateQuizOption> allOptions = optionRepository.findByQuestionIdIn(questionIds);
//
//        // Gom nhóm đáp án (Tuyệt đối KHÔNG trả về is_correct để chống gian lận)
//        Map<Long, List<QuizStartOptionResponse>> optionsMap = allOptions.stream()
//                .map(o -> QuizStartOptionResponse.builder()
//                        .id(o.getId())
//                        .content(o.getContent())
//                        .build())
//                .collect(Collectors.groupingBy(o -> {
//                    return allOptions.stream().filter(opt -> opt.getId().equals(o.getId())).findFirst().get().getQuestionId();
//                }));
//
//        // 3. Xáo trộn luôn cả vị trí ĐÁP ÁN (A B C D đảo lộn tùng phèo)
//        List<QuizStartMappingResponse> questionResponses = questions.stream()
//                .map(q -> {
//                    List<QuizStartOptionResponse> opts = optionsMap.getOrDefault(q.getId(), new ArrayList<>());
//                    Collections.shuffle(opts); // Trộn đáp án
//
//                    return QuizStartMappingResponse.builder()
//                            .id(q.getId())
//                            .content(q.getContent())
//                            .questionType(q.getQuestionType())
//                            .options(opts)
//                            .build();
//                })
//                .toList();
//
//        // 4. Trả kết quả về cho Frontend
//        return QuizStartOverallResponse.builder()
//                .quizId(quizId)
//                .timeLimit(quiz.getTimeLimitMinutes())
//                .questions(questionResponses)
//                .build();
//    }

    @Override
    public QuizStartOverallResponse startQuizMapping(Long courseId) {
        // 1. Tìm thông tin Quiz
        AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học chưa có bài kiểm tra"));

        Long quizId = quiz.getId();

        // ==========================================
        // 🌟 BỐC RANDOM 10 CÂU BẤT KỲ TRONG KHO
        // ==========================================
        List<AffiliateQuizQuestion> questions = questionRepository.findRandomQuestions(10);

        // Nếu kho rỗng
        if (questions.isEmpty()) {
            return QuizStartOverallResponse.builder()
                    .quizId(quizId)
                    .timeLimit(quiz.getTimeLimitMinutes())
                    .questions(Collections.emptyList())
                    .build();
        }

        // Xáo trộn vị trí câu hỏi
        Collections.shuffle(questions);

        // Lấy danh sách ID câu hỏi vừa bốc được
        List<Long> questionIds = questions.stream().map(AffiliateQuizQuestion::getId).toList();

        // 2. Lấy toàn bộ đáp án của các câu hỏi này
        List<AffiliateQuizOption> allOptions = optionRepository.findByQuestionIdIn(questionIds);

        // Gom nhóm đáp án
        Map<Long, List<QuizStartOptionResponse>> optionsMap = allOptions.stream()
                .map(o -> QuizStartOptionResponse.builder()
                        .id(o.getId())
                        .content(o.getContent())
                        .build())
                .collect(Collectors.groupingBy(o -> {
                    return allOptions.stream().filter(opt -> opt.getId().equals(o.getId())).findFirst().get().getQuestionId();
                }));

        // 3. Xáo trộn vị trí ĐÁP ÁN
        List<QuizStartMappingResponse> questionResponses = questions.stream()
                .map(q -> {
                    List<QuizStartOptionResponse> opts = optionsMap.getOrDefault(q.getId(), new ArrayList<>());
                    Collections.shuffle(opts); // Trộn đáp án A B C D

                    return QuizStartMappingResponse.builder()
                            .id(q.getId())
                            .content(q.getContent())
                            .questionType(q.getQuestionType())
                            .options(opts)
                            .build();
                })
                .toList();

        // 4. Trả kết quả
        return QuizStartOverallResponse.builder()
                .quizId(quizId)
                .timeLimit(quiz.getTimeLimitMinutes())
                .questions(questionResponses)
                .build();
    }

    @Override
    public List<AffiliateQuizCategory> getAllCategories() {
        // ✅ Lấy trực tiếp từ bảng Master mới tạo
        return categoryRepository.findAll();
    }

    @Override
    @Transactional // Bắt buộc có Transactional vì ta chạy 2 lệnh xóa
    public void deleteQuestion(Long id) {
        // 1. Kiểm tra xem câu hỏi có tồn tại không
        AffiliateQuizQuestion question = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi này"));

        // 2. Xóa toàn bộ đáp án (options) liên quan trước để tránh lỗi khóa ngoại
        optionRepository.deleteByQuestionId(id);

        // 3. Xóa câu hỏi gốc
        questionRepository.delete(question);
    }
}