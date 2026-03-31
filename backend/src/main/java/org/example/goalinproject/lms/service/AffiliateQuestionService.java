package org.example.goalinproject.lms.service;

import org.example.goalinproject.entity.AffiliateQuizCategory;
import org.example.goalinproject.lms.dto.request.CreateQuestionBankRequest;
import org.example.goalinproject.lms.dto.response.QuestionBankResponse;
import org.example.goalinproject.lms.dto.response.QuizStartOverallResponse;
import org.example.goalinproject.lms.dto.response.QuizStartOverallResponse;
import java.util.List;

public interface AffiliateQuestionService {
    List<QuestionBankResponse> getQuestionBank(String level, Long categoryId);

    void createQuestionInBank(CreateQuestionBankRequest request);
    void updateQuestionInBank(Long id, CreateQuestionBankRequest request);
    void deleteQuestion(Long id);

    // 🌟 SỬA DÒNG NÀY: Phải khai báo đúng kiểu trả về là QuizStartOverallResponse
    QuizStartOverallResponse startQuizMapping(Long courseId);

    // 🌟 SỬA DÒNG NÀY: Thay List<String> bằng List<AffiliateQuizCategory>
    List<AffiliateQuizCategory> getAllCategories();


}