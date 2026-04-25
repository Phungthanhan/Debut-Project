package org.example.goalinproject.lms.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.LmsPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.AffiliateQuizCategory;
import org.example.goalinproject.lms.dto.request.CourseStatusRequest;
import org.example.goalinproject.lms.dto.request.CreateCourseRequest;
import org.example.goalinproject.lms.dto.request.CreateLessonRequest;
import org.example.goalinproject.lms.dto.request.SaveQuizRequest;
import org.example.goalinproject.lms.dto.response.*;
import org.example.goalinproject.lms.service.AffiliateLmsService;
import org.example.goalinproject.lms.service.AffiliateQuestionService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/admin/lms/courses")
@RequiredArgsConstructor
public class AffiliateLmsAdminController {

    private final AffiliateLmsService lmsService;
    private final AffiliateQuestionService questionService;

    // API 3.1: Danh sách Khóa học
    @GetMapping
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_VIEW + "')")
    public ApiResponse<List<CourseResponse>> getAllCourses() {
        return ApiResponse.<List<CourseResponse>>builder()
                .code(1000)
                .message("Success")
                .result(lmsService.getAllCourses())
                .build();
    }

    // API 3.2: Tạo Khóa học
    @PostMapping
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<CreateCourseResponse> createCourse(@Valid @RequestBody CreateCourseRequest request) {
        return ApiResponse.<CreateCourseResponse>builder()
                .code(1000)
                .message("Success")
                .result(lmsService.createCourse(request))
                .build();
    }

    // API 3.2.1: Cập nhật Khóa học
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> updateCourse(
            @PathVariable("id") Long courseId,
            @Valid @RequestBody CreateCourseRequest request) {

        lmsService.updateCourse(courseId, request);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật khóa học thành công")
                .build();
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> updateCourseStatus(
            @PathVariable("id") Long courseId,
            @RequestBody CourseStatusRequest request) {

        lmsService.updateCourseStatus(courseId, request.getStatus());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật trạng thái khóa học thành công")
                .build();
    }

    @DeleteMapping("/lessons/{lessonId}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> deleteLesson(@PathVariable("lessonId") Long lessonId) {
        lmsService.deleteLesson(lessonId);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã xóa bài giảng thành công")
                .build();
    }

    // =========================================================
    // API 3.3: Danh sách Bài giảng
    // =========================================================
    @GetMapping("/{id}/lessons")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_VIEW + "')")
    public ApiResponse<java.util.List<LessonResponse>> getLessonsByCourse(@PathVariable("id") Long courseId) {
        return ApiResponse.<java.util.List<LessonResponse>>builder()
                .code(1000)
                .message("Success")
                .result(lmsService.getLessonsByCourse(courseId))
                .build();
    }

    // =========================================================
    // API 3.4: Thêm Bài giảng
    // LƯU Ý: Đường dẫn ở đây là /lessons (như bạn yêu cầu)
    // =========================================================
    @PostMapping("/lessons")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<CreateLessonResponse> createLesson(@Valid @RequestBody CreateLessonRequest request) {
        return ApiResponse.<CreateLessonResponse>builder()
                .code(1000)
                .message("Success")
                .result(lmsService.createLesson(request))
                .build();
    }

    // =========================================================
    // API 3.5: Lấy cấu trúc Quiz của Khóa học (Admin)
    // =========================================================
    @GetMapping("/{id}/quiz")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_VIEW + "')")
    public ApiResponse<QuizDetailResponse> getQuizByCourse(@PathVariable("id") Long courseId) {
        return ApiResponse.<QuizDetailResponse>builder()
                .code(1000)
                .message("Success")
                .result(lmsService.getQuizByCourse(courseId))
                .build();
    }

    @PostMapping("/{id}/quiz")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> saveQuiz(
            @PathVariable("id") Long courseId,
            @RequestBody SaveQuizRequest request) {

        lmsService.saveQuiz(courseId, request);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Lưu cấu hình bài thi thành công")
                .build();
    }


    @PutMapping("/lessons/{lessonId}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> updateLesson(
            @PathVariable("lessonId") Long lessonId,
            @Valid @RequestBody org.example.goalinproject.lms.dto.request.UpdateLessonRequest request) {

        lmsService.updateLesson(lessonId, request);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật bài giảng thành công")
                .build();
    }

    // =========================================================
    // API 3.X: Xác nhận chạy khóa học (Chuyển DRAFT -> PUBLISHED)
    // =========================================================
    @PutMapping("/{id}/publish")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> publishCourse(@PathVariable("id") Long courseId) {
        lmsService.publishCourse(courseId);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã công khai khóa học thành công")
                .build();
    }

    // ==========================================
    // 🌟 API MỚI CHO P3 (BULK DELETE & EXCEL)
    // ==========================================

    @DeleteMapping("/bulk")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')") // 🔥 SỬA CHỖ NÀY
    public ApiResponse<String> deleteQuestionsBulk(@RequestBody List<Long> ids) {
        questionService.deleteQuestionsBulk(ids);
        return ApiResponse.<String>builder()
                .code(1000)
                .message("Đã xóa " + ids.size() + " câu hỏi thành công!")
                .result("OK")
                .build();
    }

    @GetMapping("/export")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')") // 🔥 SỬA CHỖ NÀY
    public ResponseEntity<byte[]> exportExcel() {
        byte[] excelData = questionService.exportExcel();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=question_bank.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelData);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')") // 🔥 SỬA CHỖ NÀY
    public ApiResponse<String> importExcel(@RequestParam("file") MultipartFile file) {
        questionService.importExcel(file);
        return ApiResponse.<String>builder()
                .code(1000)
                .message("Import dữ liệu từ Excel thành công!")
                .result("OK")
                .build();
    }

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

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> deleteCourse(@PathVariable("id") Long courseId) {
        lmsService.deleteCourse(courseId);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã xóa khóa học thành công")
                .build();
    }
}
