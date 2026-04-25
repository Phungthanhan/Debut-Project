package org.example.goalinproject.lms.service;

import org.example.goalinproject.entity.AffiliateQuizCategory;
import org.example.goalinproject.lms.dto.request.CreateQuestionBankRequest;
import org.example.goalinproject.lms.dto.response.QuestionBankResponse;
import org.example.goalinproject.lms.dto.response.QuizStartOverallResponse;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AffiliateQuestionService {
    // 🌟 ĐÃ SỬA: Thêm questionType
    Page<QuestionBankResponse> getQuestionBank(String keyword, String level, Long categoryId, String questionType, int page, int size);
    void createQuestionInBank(CreateQuestionBankRequest request);
    void updateQuestionInBank(Long id, CreateQuestionBankRequest request);
    void deleteQuestion(Long id);
    void deleteQuestionsBulk(List<Long> ids);

    // 🌟 P3: IMPORT / EXPORT EXCEL
    byte[] exportExcel();
    void importExcel(MultipartFile file);

    // 🌟 SỬA DÒNG NÀY: Phải khai báo đúng kiểu trả về là QuizStartOverallResponse
    QuizStartOverallResponse startQuizMapping(Long courseId);

    // 🌟 SỬA DÒNG NÀY: Thay List<String> bằng List<AffiliateQuizCategory>
    List<AffiliateQuizCategory> getAllCategories();
    void reorderLessons(Long courseId, List<Long> lessonIds);
    long countBankQuestionsByCategory(Long categoryId);

    // ==========================================
    // 🌟 P4: TÍNH NĂNG THÙNG RÁC (TRASH)
    // ==========================================
    Page<QuestionBankResponse> getTrashQuestions(String keyword, String level, Long categoryId, String questionType, int page, int size);
    void restoreQuestion(Long id);
    void permanentlyDeleteQuestion(Long id);
}