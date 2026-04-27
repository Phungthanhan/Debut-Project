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
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/admin/lms/questions")
@RequiredArgsConstructor
public class AffiliateQuestionAdminController {

    private final AffiliateQuestionService questionService;

    // ==========================================
    // API 6.1: Xem kho câu hỏi (Đã thêm keyword và questionType)
    // ==========================================
    @GetMapping
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QUESTION_VIEW + "')")
    public ApiResponse<Page<QuestionBankResponse>> getQuestionBank(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String questionType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ApiResponse.<Page<QuestionBankResponse>>builder()
                .code(1000)
                .message("Thành công")
                .result(questionService.getQuestionBank(keyword, level, categoryId, questionType, page, size))
                .build();
    }

    // ==========================================
    // API 6.2: Thêm câu hỏi mới vào kho
    // ==========================================
    @PostMapping
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QUESTION_CREATE + "')")
    public ApiResponse<Void> createQuestion(@Valid @RequestBody CreateQuestionBankRequest request) {

        questionService.createQuestionInBank(request);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Thêm câu hỏi vào kho thành công")
                .build();
    }

    // ==========================================
    // API 6.3: Cập nhật câu hỏi
    // ==========================================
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

    // ==========================================
    // API 6.4: Xóa 1 câu hỏi
    // ==========================================
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QUESTION_CREATE + "')") // Tự điều chỉnh quyền phù hợp
    public ApiResponse<String> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ApiResponse.<String>builder()
                .code(1000)
                .message("Đã xóa câu hỏi khỏi kho")
                .result("OK")
                .build();
    }

    // ==========================================
    // API 6.5: Xóa HÀNG LOẠT câu hỏi
    // ==========================================
    @DeleteMapping("/bulk")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QUESTION_CREATE + "')")
    public ApiResponse<String> deleteQuestionsBulk(@RequestBody List<Long> ids) {
        questionService.deleteQuestionsBulk(ids);
        return ApiResponse.<String>builder()
                .code(1000)
                .message("Đã xóa hàng loạt câu hỏi thành công")
                .result("OK")
                .build();
    }

    // ==========================================
    // API 6.6: Xuất Excel (Export)
    // Trả về file nhị phân (byte[]) thay vì JSON
    // ==========================================
    @GetMapping("/export")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QUESTION_VIEW + "')")
    public ResponseEntity<byte[]> exportExcel() {
        byte[] excelData = questionService.exportExcel();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "Ngan_hang_cau_hoi.xlsx");
        headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

        return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
    }

    // ==========================================
    // API 6.7: Nhập Excel (Import)
    // Nhận file multipart từ giao diện
    // ==========================================
    @PostMapping("/import")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QUESTION_CREATE + "')")
    public ApiResponse<Void> importExcel(@RequestParam("file") MultipartFile file) {
        questionService.importExcel(file);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Nhập dữ liệu từ file Excel thành công")
                .build();
    }

    // ==========================================
    // Các API khác
    // ==========================================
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
    public ApiResponse<List<AffiliateQuizCategory>> getAllCategories() {
        return ApiResponse.<List<AffiliateQuizCategory>>builder()
                .code(1000)
                .message("Thành công")
                .result(questionService.getAllCategories())
                .build();
    }
    // ==========================================
    // API 6.8: Đếm số lượng câu hỏi trong kho theo Danh mục
    // (Dành cho việc validate lúc cấu hình Bài thi)
    // ==========================================
    @GetMapping("/count")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QUESTION_VIEW + "')")
    public ApiResponse<Long> countBankQuestions(@RequestParam(required = false) Long categoryId) {

        long count = questionService.countBankQuestionsByCategory(categoryId);

        return ApiResponse.<Long>builder()
                .code(1000)
                .message("Đếm thành công")
                .result(count)
                .build();
    }
    @PutMapping("/courses/{courseId}/lessons/reorder")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> reorderLessons(
            @PathVariable Long courseId,
            @RequestBody List<Long> lessonIds) {
            questionService.reorderLessons(courseId, lessonIds);
            return ApiResponse.<Void>builder()
                    .code(1000)
                    .message("Đã cập nhật lại thứ tự bài giảng")
                    .build();
    }

    // ==========================================
    // API 6.9: Xem danh sách câu hỏi trong Thùng rác
    // ==========================================
    @GetMapping("/trash")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QUESTION_VIEW + "')")
    public ApiResponse<Page<QuestionBankResponse>> getTrashQuestions(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String questionType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ApiResponse.<Page<QuestionBankResponse>>builder()
                .code(1000)
                .message("Thành công")
                .result(questionService.getTrashQuestions(keyword, level, categoryId, questionType, page, size))
                .build();
    }

    // ==========================================
    // API 6.10: Khôi phục câu hỏi từ Thùng rác
    // ==========================================
    @PostMapping("/{id}/restore")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QUESTION_CREATE + "')")
    public ApiResponse<Void> restoreQuestion(@PathVariable Long id) {
        questionService.restoreQuestion(id);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Khôi phục câu hỏi thành công")
                .build();
    }

    // ==========================================
    // API 6.11: Xóa vĩnh viễn (Hard Delete)
    // ==========================================
    @DeleteMapping("/{id}/permanent")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QUESTION_CREATE + "')")
    public ApiResponse<Void> permanentlyDeleteQuestion(@PathVariable Long id) {
        questionService.permanentlyDeleteQuestion(id);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã xóa vĩnh viễn câu hỏi")
                .build();
    }
}