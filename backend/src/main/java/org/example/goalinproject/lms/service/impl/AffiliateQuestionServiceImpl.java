package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.lms.dto.request.CreateQuestionBankRequest;
import org.example.goalinproject.lms.dto.response.QuestionBankResponse;
import org.example.goalinproject.lms.dto.response.QuizOptionResponse;
import org.example.goalinproject.lms.service.AffiliateQuestionService;
import org.example.goalinproject.repository.AffiliateLessonRepository;
import org.example.goalinproject.repository.AffiliateQuizCategoryRepository;
import org.example.goalinproject.repository.AffiliateQuizOptionRepository;
import org.example.goalinproject.repository.AffiliateQuizQuestionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.goalinproject.lms.dto.response.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.example.goalinproject.lms.dto.response.QuizStartOverallResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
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
    private final AffiliateLessonRepository lessonRepository;
    private final AffiliateQuizQuestionRepository questionRepository;
    private final AffiliateQuizOptionRepository optionRepository;
    private final AffiliateQuizCategoryRepository categoryRepository;

    // ==========================================
    // 🌟 ĐÃ SỬA LỖI: Cập nhật chữ ký hàm khớp với Interface
    // ==========================================
    @Override
    public Page<QuestionBankResponse> getQuestionBank(String keyword, String level, Long categoryId, String questionType, int page, int size) {

        String safeKeyword = (keyword == null) ? "" : keyword.trim();
        String safeLevel = (level == null) ? "" : level;
        String safeType = (questionType == null) ? "" : questionType;
        Long safeCategoryId = (categoryId == null) ? 0L : categoryId; // 0L là lấy tất cả

        // 🌟 TẠO ĐỐI TƯỢNG PHÂN TRANG
        Pageable pageable = PageRequest.of(page, size);

        // 🌟 TRUYỀN PAGEABLE VÀO REPOSITORY ĐỂ LẤY DỮ LIỆU DẠNG PAGE
        Page<AffiliateQuizQuestion> questionPage =
                questionRepository.findBankQuestions(safeLevel, safeType, safeCategoryId, safeKeyword, pageable);

        if (questionPage.isEmpty()) {
            return Page.empty(pageable);
        }

        // Lấy danh sách ID để query đáp án (Tránh lỗi N+1 Query)
        List<Long> questionIds = questionPage.getContent().stream()
                .filter(q -> !q.getQuestionType().equals("ESSAY")) // Lọc bỏ câu tự luận
                .map(AffiliateQuizQuestion::getId)
                .toList();
        List<AffiliateQuizOption> allOptions = questionIds.isEmpty() ? Collections.emptyList() : optionRepository.findByQuestionIdIn(questionIds);

        Map<Long, List<QuizOptionResponse>> optionsMap = allOptions.stream()
                .map(o -> QuizOptionResponse.builder()
                        .id(o.getId())
                        .content(o.getContent())
                        .isCorrect(o.getIsCorrect())
                        .questionId(o.getQuestionId())
                        .build())
                .collect(Collectors.groupingBy(QuizOptionResponse::getQuestionId));

        // 🌟 MAP TỪ PAGE<ENTITY> SANG PAGE<DTO>
        return questionPage.map(q -> QuestionBankResponse.builder()
                .id(q.getId())
                .content(q.getContent())
                .questionType(q.getQuestionType())
                .level(q.getLevel())
                .categoryId(q.getCategoryId())
                .explanation(q.getExplanation())
                .gradingMode(q.getGradingMode())
                .options(optionsMap.getOrDefault(q.getId(), Collections.emptyList()))
                .build());
    }

    @Override
    @Transactional
    public void createQuestionInBank(CreateQuestionBankRequest request) {
        if (questionRepository.existsByContentAndDeletedAtIsNull(request.getContent().trim())) {
            throw new RuntimeException("Nội dung câu hỏi này đã tồn tại trong kho!");
        }

        if (!"ESSAY".equals(request.getQuestionType())) {
            if (request.getOptions() == null || request.getOptions().size() < 2) {
                throw new RuntimeException("Câu hỏi trắc nghiệm phải có ít nhất 2 đáp án");
            }
        }

        AffiliateQuizQuestion question = AffiliateQuizQuestion.builder()
                .content(request.getContent())
                .questionType(request.getQuestionType())
                .level(request.getLevel())
                .categoryId(request.getCategoryId())
                .gradingMode(request.getGradingMode())
                // 🌟 ĐÃ SỬA: Lưu explanation vào DB
                .explanation(request.getExplanation())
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
        if (!"ESSAY".equals(request.getQuestionType())) {
            if (request.getOptions() == null || request.getOptions().size() < 2) {
                throw new RuntimeException("Câu hỏi trắc nghiệm phải có ít nhất 2 đáp án");
            }
        }

        if (questionRepository.existsByContentAndIdNotAndDeletedAtIsNull(request.getContent().trim(), id)) {
            throw new RuntimeException("Nội dung câu hỏi này trùng với một câu khác trong kho!");
        }

        AffiliateQuizQuestion question = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi"));

        question.setContent(request.getContent());
        question.setLevel(request.getLevel());
        question.setQuestionType(request.getQuestionType());
        question.setCategoryId(request.getCategoryId());
        question.setGradingMode(request.getGradingMode());
        // 🌟 ĐÃ SỬA: Cập nhật explanation vào DB
        question.setExplanation(request.getExplanation());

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
        // ✅ ÁP DỤNG SOFT DELETE:
        question.setDeletedAt(java.time.LocalDateTime.now());
        questionRepository.save(question);
    }

// ==========================================
    // 🌟 P3: TÍNH NĂNG XÓA HÀNG LOẠT VÀ EXCEL
    // ==========================================

    @Override
    @Transactional
    public void deleteQuestionsBulk(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return;
        // ✅ ÁP DỤNG SOFT DELETE HÀNG LOẠT:
        List<AffiliateQuizQuestion> questions = questionRepository.findAllById(ids);
        questions.forEach(q -> q.setDeletedAt(java.time.LocalDateTime.now()));
        questionRepository.saveAll(questions);
    }

    @Override
    public byte[] exportExcel() {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Question Bank");
            Row headerRow = sheet.createRow(0);
            // Cập nhật thêm cột Chế độ chấm (Grading Mode) cho chuẩn bài
            String[] columns = {"ID", "Chủ đề (ID)", "Độ khó", "Loại", "Chế độ chấm", "Nội dung", "Giải thích/Đáp án mẫu",
                    "Đáp án 1", "Đúng/Sai (1/0)", "Đáp án 2", "Đ/S", "Đáp án 3", "Đ/S", "Đáp án 4", "Đ/S"};

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
            }

            List<AffiliateQuizQuestion> questions = questionRepository.findByQuizIdIsNullAndDeletedAtIsNull();
            List<Long> qIds = questions.stream().map(AffiliateQuizQuestion::getId).toList();
            List<AffiliateQuizOption> allOptions = optionRepository.findByQuestionIdIn(qIds);

            Map<Long, List<AffiliateQuizOption>> optionsMap = allOptions.stream()
                    .collect(Collectors.groupingBy(AffiliateQuizOption::getQuestionId));

            int rowIdx = 1;
            for (AffiliateQuizQuestion q : questions) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(q.getId());
                row.createCell(1).setCellValue(q.getCategoryId() != null ? q.getCategoryId() : 0);
                row.createCell(2).setCellValue(q.getLevel() != null ? q.getLevel() : "EASY");
                row.createCell(3).setCellValue(q.getQuestionType());
                row.createCell(4).setCellValue(q.getGradingMode() != null ? q.getGradingMode() : "AUTO"); // 🌟 Cột mới
                row.createCell(5).setCellValue(q.getContent());
                row.createCell(6).setCellValue(q.getExplanation() != null ? q.getExplanation() : "");

                List<AffiliateQuizOption> opts = optionsMap.getOrDefault(q.getId(), Collections.emptyList());
                int colIdx = 7;
                // Xuất tối đa 4 đáp án (nếu là câu tự luận thì đoạn này sẽ bị bỏ trống)
                for (int i = 0; i < 4; i++) {
                    if (i < opts.size()) {
                        row.createCell(colIdx++).setCellValue(opts.get(i).getContent());
                        row.createCell(colIdx++).setCellValue(opts.get(i).getIsCorrect() ? "1" : "0");
                    } else {
                        row.createCell(colIdx++).setCellValue("");
                        row.createCell(colIdx++).setCellValue("");
                    }
                }
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi xuất file Excel: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void importExcel(MultipartFile file) {
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Bỏ qua Header

                // 1. Kiểm tra cột Nội dung (Cột số 5 - Cột F)
                Cell contentCell = row.getCell(5);
                if (contentCell == null || contentCell.getStringCellValue().trim().isEmpty()) continue;

                // 2. Khởi tạo đối tượng Question ngay từ đầu để có biến 'q' sử dụng
                AffiliateQuizQuestion q = new AffiliateQuizQuestion();

                // 3. Xử lý tìm ID chủ đề dựa trên Tên (Cột số 1 - Cột B)
                Cell categoryNameCell = row.getCell(1);
                if (categoryNameCell != null && categoryNameCell.getCellType() == CellType.STRING) {
                    String catName = categoryNameCell.getStringCellValue().trim();
                    // Tìm ID dựa trên tên chủ đề từ Database
                    Long catId = categoryRepository.findByName(catName)
                            .map(AffiliateQuizCategory::getId)
                            .orElse(null);
                    q.setCategoryId(catId);
                }

                // 4. Gán các thông tin cơ bản khác
                q.setLevel(row.getCell(2) != null ? row.getCell(2).getStringCellValue() : "EASY");
                q.setQuestionType(row.getCell(3) != null ? row.getCell(3).getStringCellValue() : "SINGLE_CHOICE");

                // 5. Lấy cột Chế độ chấm (Cột số 4 - Cột E)
                Cell gradingCell = row.getCell(4);
                q.setGradingMode(gradingCell != null && !gradingCell.getStringCellValue().trim().isEmpty()
                        ? gradingCell.getStringCellValue() : "AUTO");

                // 6. Gán nội dung và giải thích
                q.setContent(contentCell.getStringCellValue());
                q.setExplanation(row.getCell(6) != null ? row.getCell(6).getStringCellValue() : "");

                // Luôn đánh dấu là câu hỏi từ kho
                q.setIsFromBank(true);

                // 7. Lưu câu hỏi vào Database để lấy ID sinh ra
                q = questionRepository.save(q);

                // 8. Nếu là câu hỏi tự luận (ESSAY) thì kết thúc vòng lặp tại đây
                if ("ESSAY".equalsIgnoreCase(q.getQuestionType())) {
                    continue;
                }

                // 9. Xử lý Import đáp án (Từ cột số 7 trở đi)
                List<AffiliateQuizOption> optionsToSave = new ArrayList<>();
                int colIdx = 7;
                for (int i = 0; i < 4; i++) {
                    Cell optCell = row.getCell(colIdx++);
                    Cell correctCell = row.getCell(colIdx++);

                    if (optCell != null && optCell.getCellType() == CellType.STRING && !optCell.getStringCellValue().trim().isEmpty()) {
                        boolean isCorrect = false;
                        if (correctCell != null) {
                            if (correctCell.getCellType() == CellType.STRING) {
                                // Chấp nhận cả "1" hoặc "TRUE" (không phân biệt hoa thường)
                                String val = correctCell.getStringCellValue().trim();
                                isCorrect = "1".equals(val) || "TRUE".equalsIgnoreCase(val);
                            } else if (correctCell.getCellType() == CellType.NUMERIC) {
                                isCorrect = correctCell.getNumericCellValue() == 1.0;
                            }
                        }
                        optionsToSave.add(AffiliateQuizOption.builder()
                                .questionId(q.getId())
                                .content(optCell.getStringCellValue())
                                .isCorrect(isCorrect)
                                .build());
                    }
                }

                if (!optionsToSave.isEmpty()) {
                    optionRepository.saveAll(optionsToSave);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Đọc file Excel thất bại. Chi tiết: " + e.getMessage());
        }
    }
    @Override
    public long countBankQuestionsByCategory(Long categoryId) {
        return questionRepository.countBankQuestionsByCategory(categoryId);
    }

    @Override
    @Transactional
    public void reorderLessons(Long courseId, List<Long> lessonIds) {
        List<AffiliateLesson> lessons = lessonRepository.findAllById(lessonIds);

        for (int i = 0; i < lessonIds.size(); i++) {
            final int currentIndex = i;
            Long currentLessonId = lessonIds.get(i);

            lessons.stream()
                    .filter(l -> l.getId().equals(currentLessonId) && l.getCourseId().equals(courseId))
                    .findFirst()
                    .ifPresent(lesson -> lesson.setOrderIndex(currentIndex + 1));
        }

        lessonRepository.saveAll(lessons);
    }

    // ==========================================
    // 🌟 P4: TÍNH NĂNG THÙNG RÁC (TRASH)
    // ==========================================
    @Override
    public Page<QuestionBankResponse> getTrashQuestions(String keyword, String level, Long categoryId, String questionType, int page, int size) {
        String safeKeyword = (keyword == null) ? "" : keyword.trim();
        String safeLevel = (level == null) ? "" : level;
        String safeType = (questionType == null) ? "" : questionType;
        Long safeCategoryId = (categoryId == null) ? 0L : categoryId;

        Pageable pageable = PageRequest.of(page, size);
        Page<AffiliateQuizQuestion> questionPage =
                questionRepository.findTrashQuestions(safeLevel, safeType, safeCategoryId, safeKeyword, pageable);

        if (questionPage.isEmpty()) return Page.empty(pageable);

        List<Long> questionIds = questionPage.getContent().stream()
                .filter(q -> !q.getQuestionType().equals("ESSAY"))
                .map(AffiliateQuizQuestion::getId)
                .toList();
        List<AffiliateQuizOption> allOptions = questionIds.isEmpty() ? Collections.emptyList() : optionRepository.findByQuestionIdIn(questionIds);

        Map<Long, List<QuizOptionResponse>> optionsMap = allOptions.stream()
                .map(o -> QuizOptionResponse.builder()
                        .id(o.getId())
                        .content(o.getContent())
                        .isCorrect(o.getIsCorrect())
                        .questionId(o.getQuestionId())
                        .build())
                .collect(Collectors.groupingBy(QuizOptionResponse::getQuestionId));

        return questionPage.map(q -> QuestionBankResponse.builder()
                .id(q.getId())
                .content(q.getContent())
                .questionType(q.getQuestionType())
                .level(q.getLevel())
                .categoryId(q.getCategoryId())
                .explanation(q.getExplanation())
                .gradingMode(q.getGradingMode())
                .options(optionsMap.getOrDefault(q.getId(), Collections.emptyList()))
                .build());
    }

    @Override
    @Transactional
    public void restoreQuestion(Long id) {
        AffiliateQuizQuestion question = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi trong thùng rác"));

        // 🛡️ CHẶN KHÔI PHỤC NẾU TRÙNG LẶP NỘI DUNG (Chuẩn Enterprise)
        if (questionRepository.existsByContentAndDeletedAtIsNull(question.getContent().trim())) {
            throw new RuntimeException("Không thể khôi phục! Trong kho đang có một câu hỏi mang nội dung y hệt.");
        }

        question.setDeletedAt(null); // Gỡ xóa mềm
        questionRepository.save(question);
    }

    @Override
    @Transactional
    public void permanentlyDeleteQuestion(Long id) {
        AffiliateQuizQuestion question = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi"));
        // Quét sạch đáp án và câu hỏi
        optionRepository.deleteByQuestionId(id);
        questionRepository.delete(question);
    }

}