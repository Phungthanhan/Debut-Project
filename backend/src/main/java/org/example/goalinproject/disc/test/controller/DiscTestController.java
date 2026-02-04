package org.example.goalinproject.disc.test.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.admin.dto.response.SubmitTestResponse;
import org.example.goalinproject.disc.admin.service.DiscTestService;
import org.example.goalinproject.disc.enums.DiscAttemptStatus;
import org.example.goalinproject.disc.enums.DiscResultLevel;
import org.example.goalinproject.disc.test.dto.request.CreateSessionRequest;
import org.example.goalinproject.disc.test.dto.request.SyncDraftRequest;
import org.example.goalinproject.disc.test.dto.response.*;
import org.example.goalinproject.disc.test.service.ClientDiscTestService;
import org.example.goalinproject.entity.DiscTestAttempt;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.DiscTestAttemptRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/disc")
@RequiredArgsConstructor
public class DiscTestController {

    private final ClientDiscTestService discTestService;
    private final DiscTestAttemptRepository discTestAttemptRepository;

    // API 1: Trigger thủ công (Dành cho nút "Gửi lại email" trên UI)
    @PostMapping("/results/{resultId}/email")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<String> resendEmail(
            @CurrentUser User user,
            @PathVariable Long resultId) {

        // Gọi service
        discTestService.sendReportToEmail(user.getId(), resultId);

        return ApiResponse.<String>builder()
                .message("Yêu cầu gửi email đã được tiếp nhận.")
                .result("Vui lòng kiểm tra hòm thư của bạn trong giây lát.")
                .build();
    }

    // API 2: API GIẢ LẬP THANH TOÁN (Dev Only - Để test luồng Webhook)
    // Lưu ý: API này không cần check @CurrentUser chặt chẽ vì là dev tool,
    // nhưng thực tế nên bảo vệ bằng Role ADMIN
    @PostMapping("/dev/fake-payment/{resultId}")
    public ApiResponse<String> fakePaymentSuccess(@PathVariable Long resultId) {

        // 1. Tìm Attempt
        DiscTestAttempt attempt = discTestAttemptRepository.findById(resultId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài làm"));

        // 2. Update trạng thái lên FULL (Giả vờ đã thanh toán xong)
        attempt.setResultLevel(DiscResultLevel.full);
        attempt.setStatus(DiscAttemptStatus.submitted);
        discTestAttemptRepository.save(attempt);

        // 3. TRIGGER: Gọi hàm gửi mail ngay lập tức
        // Lưu ý: Cần userId từ bài test
        discTestService.sendReportToEmail(attempt.getUserId(), resultId);

        return ApiResponse.<String>builder()
                .message("Giả lập thanh toán thành công!")
                .result("Đã nâng cấp lên FULL và kích hoạt gửi email cho User ID: " + attempt.getUserId())
                .build();
    }

    @GetMapping("/templates/available")
    public ApiResponse<List<DiscTemplateResponse>> getAvailableTemplates() {
        // 1. Gọi Service xử lý
        List<DiscTemplateResponse> result = discTestService.getAvailableTemplates();

        // 2. Trả về ApiResponse
        return ApiResponse.<List<DiscTemplateResponse>>builder()
                .code(1000)
                .message("Lấy danh sách bài test thành công")
                .result(result)
                .build();
    }

    @GetMapping("/templates/{id}")
    public ApiResponse<DiscTemplateDetailResponse> getTemplateDetail(@PathVariable Long id) {
        DiscTemplateDetailResponse result = discTestService.getTemplateDetail(id);

        return ApiResponse.<DiscTemplateDetailResponse>builder()
                .code(1000)
                .message("Lấy thông tin bài test thành công")
                .result(result)
                .build();
    }

    @PostMapping("/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<DiscSessionResponse> createSession(@CurrentUser User user, @RequestBody CreateSessionRequest request) {

        DiscSessionResponse result = discTestService.createSession(user.getId(), request);

        return ApiResponse.<DiscSessionResponse>builder()
                        .code(201) // 201 Created
                        .message("Tạo session làm bài thành công")
                        .result(result)
                        .build();
    }

    @GetMapping("/sessions/{sessionId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<DiscSessionResponse> getSessionDetail(
            @CurrentUser User user, // Lấy user hiện tại để check quyền chủ sở hữu
            @PathVariable Long sessionId) {

        DiscSessionResponse result = discTestService.getSessionDetail(user.getId(), sessionId);

        return ApiResponse.<DiscSessionResponse>builder()
                .code(1000)
                .message("Lấy thông tin session thành công")
                .result(result)
                .build();
    }

    @GetMapping("/sessions/{sessionId}/questions")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<DiscQuestionResponse>> getSessionQuestions(
            @CurrentUser User user, // Lấy user từ token
            @PathVariable Long sessionId) {

        List<DiscQuestionResponse> result = discTestService.getQuestionsBySession(user.getId(), sessionId);

        return ApiResponse.<List<DiscQuestionResponse>>builder()
                .code(1000)
                .message("Lấy bộ câu hỏi thành công")
                .result(result)
                .build();
    }

    @PutMapping("/sessions/{sessionId}/sync-draft")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Object> syncDraft(
            @CurrentUser User user,
            @PathVariable Long sessionId,
            @RequestBody SyncDraftRequest request) {

        discTestService.syncDraft(user.getId(), sessionId, request);

        // Trả về message success đơn giản
        return ApiResponse.builder()
                .code(200) // Hoặc 1000 tùy quy ước của bạn
                .message("Synced successfully")
                .build();
    }

    @PostMapping("/sessions/{sessionId}/submit")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<SubmitTestResponse> submitTest(
            @CurrentUser User user,
            @PathVariable Long sessionId,
            @RequestBody SyncDraftRequest request) { // Dùng lại DTO request của sync-draft

        SubmitTestResponse result = discTestService.submitTest(user.getId(), sessionId, request);

        return ApiResponse.<SubmitTestResponse>builder()
                .code(200)
                .message("Nộp bài thành công")
                .result(result)
                .build();
    }

    @GetMapping("/summary")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<DiscSummaryResponse> getSummary(@CurrentUser User user) {
        DiscSummaryResponse result = discTestService.getSummary(user.getId());

        return ApiResponse.<DiscSummaryResponse>builder()
                .code(1000)
                .message("Lấy thông tin tổng quan thành công")
                .result(result)
                .build();
    }

    @GetMapping("/results")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<DiscHistoryResponse>> getHistory(@CurrentUser User user) {

        List<DiscHistoryResponse> result = discTestService.getHistory(user.getId());

        return ApiResponse.<List<DiscHistoryResponse>>builder()
                .code(1000)
                .message("Lấy lịch sử làm bài thành công")
                .result(result)
                .build();
    }

    @GetMapping("/results/{resultId}/entitlement")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<DiscEntitlementResponse> checkEntitlement(
            @CurrentUser User user,
            @PathVariable Long resultId) {

        DiscEntitlementResponse result = discTestService.checkEntitlement(user.getId(), resultId);

        return ApiResponse.<DiscEntitlementResponse>builder()
                .code(1000)
                .message("Kiểm tra quyền truy cập thành công")
                .result(result)
                .build();
    }

    @GetMapping("/results/{resultId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<DiscResultDetailResponse> getResultDetail(
            @CurrentUser User user,
            @PathVariable Long resultId) {

        DiscResultDetailResponse result = discTestService.getResultDetail(user.getId(), resultId);

        return ApiResponse.<DiscResultDetailResponse>builder()
                .code(1000)
                .message("Lấy kết quả chi tiết thành công")
                .result(result)
                .build();
    }

    @GetMapping("/results/{resultId}/pdf")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<byte[]> downloadReport(
            @CurrentUser User user,
            @PathVariable Long resultId) {

        // 1. Gọi Service lấy mảng byte của file PDF (Đã bao gồm logic tạo HTML -> PDF)
        byte[] pdfBytes = discTestService.getReportPdf(user.getId(), resultId);

        // 2. Tạo tên file (Ví dụ: DISC_Result_105.pdf)
        String fileName = "DISC_Result_" + resultId + ".pdf";

        // 3. Trả về ResponseEntity kèm Header để trình duyệt tải xuống
        return ResponseEntity.ok()
                // Header này bảo trình duyệt: "Đừng mở tab mới, hãy tải về máy"
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                // Header này bảo trình duyệt: "Đây là file PDF"
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate")
                .header(HttpHeaders.PRAGMA, "no-cache")
                .header(HttpHeaders.EXPIRES, "0")
                .body(pdfBytes);
    }
}