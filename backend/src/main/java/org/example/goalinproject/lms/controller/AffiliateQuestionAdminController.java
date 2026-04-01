package org.example.goalinproject.lms.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.LmsPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.AffiliateQuizCategory;
import org.example.goalinproject.lms.dto.request.CreateQuestionBankRequest;
import org.example.goalinproject.lms.dto.response.QuestionBankResponse;
import org.example.goalinproject.lms.dto.response.QuizStartOverallResponse;
import org.example.goalinproject.lms.service.AffiliateQuestionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/lms/questions")
@RequiredArgsConstructor
public class AffiliateQuestionAdminController {

    private final AffiliateQuestionService questionService;

    // API 6.1: Xem kho câu hỏi (Có thể truyền thêm tham số ?level=EASY)
    @GetMapping
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QUESTION_VIEW + "')")
    public ApiResponse<List<QuestionBankResponse>> getQuestionBank(
            @RequestParam(required = false) String level,
            @RequestParam(required = false) Long categoryId) { // 🌟 Bắt buộc phải có required = false

        return ApiResponse.<List<QuestionBankResponse>>builder()
                .code(1000)
                .message("Thành công")
                .result(questionService.getQuestionBank(level, categoryId))
                .build();
    }

    // API 6.2: Thêm câu hỏi mới vào kho
    @PostMapping
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QUESTION_CREATE + "')")
    public ApiResponse<Void> createQuestion(@Valid @RequestBody CreateQuestionBankRequest request) {

        questionService.createQuestionInBank(request);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Thêm câu hỏi vào kho thành công")
                .build();
    }

    // API 6.3: Cập nhật câu hỏi
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QUESTION_CREATE + "')")
    public ApiResponse<Void> updateQuestion(
            @PathVariable Long id,
            @Valid @RequestBody CreateQuestionBankRequest request) {

        questionService.updateQuestionInBank(id, request);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật câu hỏi thành công")
                .build();
    }

    // API 6.4: Bắt đầu lấy đề thi (cơ chế mapping)
    @GetMapping("/start")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<QuizStartOverallResponse> startQuiz(@RequestParam Long courseId) {

        return ApiResponse.<QuizStartOverallResponse>builder()
                .code(1000)
                .message("Lấy đề thi thành công")
                .result(questionService.startQuizMapping(courseId))
                .build();
    }

    @GetMapping("/categories")
    public ApiResponse<List<AffiliateQuizCategory>> getAllCategories() { // 🌟 Kiểu trả về là List Entity
        return ApiResponse.<List<AffiliateQuizCategory>>builder()
                .code(1000)
                .message("Thành công")
                .result(questionService.getAllCategories())
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()") // Bạn tự điều chỉnh quyền nếu cần
    public ApiResponse<String> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ApiResponse.<String>builder()
                .code(1000)
                .message("Đã xóa câu hỏi khỏi kho")
                .result("OK")
                .build();
    }
}