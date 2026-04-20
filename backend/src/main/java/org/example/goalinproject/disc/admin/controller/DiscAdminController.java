package org.example.goalinproject.disc.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.DiscPermissions; // Import Constant
import org.example.goalinproject.common.qrcode.QRCodeService;
import org.example.goalinproject.disc.admin.dto.request.*;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.admin.dto.response.*;
import org.example.goalinproject.disc.admin.service.DiscTestService;
import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscTestStatus;
import org.example.goalinproject.disc.test.dto.response.DiscReportListResponse;
import org.example.goalinproject.disc.test.dto.response.DiscTemplateResponse;
import org.example.goalinproject.entity.DiscTest;
import org.example.goalinproject.entity.User;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/admin/disc")
@RequiredArgsConstructor
public class DiscAdminController {

    private final DiscTestService discTestService;
    private final QRCodeService qrCodeService;

    @PostMapping("/templates")
    // SỬ DỤNG PERMISSION CONSTANT TẠI ĐÂY
    // Spring sẽ check: Trong list authority của user có chuỗi "DISC_TEMPLATE_CREATE" không?
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_CREATE + "')")
    public ApiResponse<Map<String, Object>> createTemplate(@CurrentUser User user, @RequestBody @Valid CreateDiscTestRequest request) {

        DiscTest newTest = discTestService.createTemplate(user.getId(), request);

        Map<String, Object> result = new HashMap<>();
        result.put("id", newTest.getId());
        result.put("code", newTest.getCode());
        result.put("status", newTest.getStatus());

        return ApiResponse.<Map<String, Object>>builder()
                .code(1000)
                .message("Tạo bài test thành công")
                .result(result)
                .build();
    }

    @PutMapping("/templates/{templateId}")
    // Sử dụng Permission UPDATE (Đã định nghĩa ở file Constant và DB)
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
    public ApiResponse<Map<String, Object>> updateTemplate(
            @CurrentUser User user, // [THÊM]
            @PathVariable Long templateId,
            @RequestBody @Valid UpdateDiscTestRequest request) {

        DiscTest updatedTest = discTestService.updateTemplate(user.getId(), templateId, request);

        // Map kết quả trả về rút gọn
        Map<String, Object> result = new HashMap<>();
        result.put("id", updatedTest.getId());
        result.put("title", updatedTest.getTitle());
        // Có thể trả thêm nếu cần:
        // result.put("targetType", updatedTest.getTargetType());

        return ApiResponse.<Map<String, Object>>builder()
                .code(1000)
                .message("Cập nhật thành công")
                .result(result)
                .build();
    }

    @PostMapping("/templates/{templateId}/clone")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_CLONE + "')")
    public ApiResponse<Map<String, Object>> cloneTemplate(
            // 2. Phải có ("id") ở đây và khớp tên với bên trên
            @PathVariable("templateId") Long id,
            @CurrentUser User user,
            @RequestBody(required = false) CloneDiscTestRequest request
    ) {
        String customCode = (request != null) ? request.getNewCode() : null;
        Map<String, Object> result = discTestService.cloneTemplate(user.getId(), id, customCode);

        return ApiResponse.<Map<String, Object>>builder()
                .code(1000)
                .result(result)
                .message("Nhân bản thành công")
                .build();
    }

    @PatchMapping("/templates/{templateId}/status")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_PUBLISH + "')")
    public ApiResponse<Void> updateStatus(
            @PathVariable Long templateId,
            @RequestBody @Valid UpdateDiscStatusRequest request) {

        discTestService.updateStatus(templateId, request.getStatus());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật trạng thái thành công")
                .build();
    }

    @GetMapping("/templates")
    // Dùng quyền VIEW đã định nghĩa
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_VIEW + "')")
    public ApiResponse<Page<DiscTestResponse>> getTemplates(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) DiscTestStatus status,
            @RequestParam(required = false) String keyword, // Thêm search keyword cho tiện
            @RequestParam(required = false) AccessLevel accessLevel,
            @CurrentUser User user // [THÊM]
    ) {
        boolean isAdmin = user.getRoles().stream()
                .anyMatch(r -> r.getName().equals("ADMIN") || r.getName().equals("OFFICE_ADMIN"));

        Long filterByCreator = isAdmin ? null : user.getId();

        Page<DiscTestResponse> result = discTestService.getTemplates(page, limit, status, keyword, accessLevel, filterByCreator);

        return ApiResponse.<Page<DiscTestResponse>>builder()
                .code(1000)
                .message("Lấy danh sách thành công")
                .result(result)
                .build();
    }

    @GetMapping("/templates/{templateId}")
    // Tái sử dụng quyền VIEW
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_VIEW + "')")
    public ApiResponse<DiscTestDetailResponse> getTemplateDetail(@PathVariable Long templateId) {

        DiscTestDetailResponse result = discTestService.getTemplateDetail(templateId);

        return ApiResponse.<DiscTestDetailResponse>builder()
                .code(1000)
                .message("Lấy chi tiết template thành công")
                .result(result)
                .build();
    }

    @PostMapping("/templates/{id}/approval")
    // Chỉ cho phép OFFICE_ADMIN hoặc ADMIN cấp cao
    @PreAuthorize("hasRole('OFFICE_ADMIN')")
    public ApiResponse<String> approveTemplate(
            @PathVariable Long id,
            @RequestBody ApprovalRequest request
    ) {
        discTestService.approveTemplate(id, request);

        String msg = request.isApproved() ? "Đã duyệt và xuất bản bài test." : "Đã trả về bản nháp.";
        return ApiResponse.<String>builder()
                .message(msg)
                .build();
    }

    @PatchMapping("/templates/{templateId}/pricing")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_MANAGE_PRICING + "')")
    public ApiResponse<Void> updatePricing(
            @PathVariable Long templateId,
            @RequestBody @Valid UpdateDiscPricingRequest request) {

        discTestService.updatePricing(templateId, request);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật giá thành công")
                .build();
    }

    @GetMapping("/templates/{templateId}/preview")
    // Vẫn dùng quyền VIEW (hoặc tạo quyền PREVIEW riêng nếu muốn chặt chẽ)
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_VIEW + "')")
    public ApiResponse<DiscTestPreviewResponse> previewTemplate(@PathVariable Long templateId) {

        DiscTestPreviewResponse result = discTestService.previewTemplate(templateId);

        return ApiResponse.<DiscTestPreviewResponse>builder()
                .code(1000)
                .message("Lấy dữ liệu xem trước thành công")
                .result(result)
                .build();
    }

    @PostMapping("/templates/{templateId}/questions")
    // Dùng quyền UPDATE template vì thêm câu hỏi là sửa nội dung template
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_QUESTION_MANAGE + "')")
    public ApiResponse<Map<String, Object>> createQuestion(
            @PathVariable Long templateId,
            @RequestBody @Valid CreateDiscQuestionRequest request) {

        Map<String, Object> result = discTestService.createQuestion(templateId, request);

        return ApiResponse.<Map<String, Object>>builder()
                .code(1000)
                .message("Thêm câu hỏi thành công")
                .result(result)
                .build();
    }

    @PostMapping(value = "/templates/{templateId}/questions/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_QUESTION_IMPORT + "')")
    public ApiResponse<DiscImportResponse> importQuestions(
            @CurrentUser User user,
            @PathVariable Long templateId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "mode", defaultValue = "APPEND") String mode) { // <-- Thêm tham số mode

        // Truyền mode xuống service
        DiscImportResponse result = discTestService.importQuestions(user, templateId, file, mode);

        return ApiResponse.<DiscImportResponse>builder()
                .code(1000)
                .message("Import hoàn tất")
                .result(result)
                .build();
    }

    @GetMapping("/templates/{templateId}/attempts/stats") // Endpoint riêng cho thống kê
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_ANALYTICS_VIEW + "')")
    public ApiResponse<DiscTestStatsResponse> getTemplateStats(@PathVariable Long templateId) {

        DiscTestStatsResponse result = discTestService.getTemplateStats(templateId);

        return ApiResponse.<DiscTestStatsResponse>builder()
                .code(1000)
                .message("Lấy thống kê lượt làm bài thành công")
                .result(result)
                .build();
    }

    @GetMapping("/attempts") // Endpoint chung: /admin/disc/attempts
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_ATTEMPT_VIEW_LIST + "')")
    public ApiResponse<Page<DiscTestAttemptResponse>> filterAttempts(
            @ParameterObject DiscAttemptFilterRequest filterRequest,
            @ParameterObject @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<DiscTestAttemptResponse> result = discTestService.filterAttempts(filterRequest, pageable);

        return ApiResponse.<Page<DiscTestAttemptResponse>>builder()
                .code(1000)
                .message("Lấy danh sách bài làm thành công")
                .result(result)
                .build();
    }

    @GetMapping("/attempts/{attemptId}")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_ATTEMPT_VIEW_DETAIL + "')")
    public ApiResponse<DiscTestAttemptDetailResponse> getAttemptDetail(@PathVariable Long attemptId) {

        DiscTestAttemptDetailResponse result = discTestService.getAttemptDetail(attemptId);

        return ApiResponse.<DiscTestAttemptDetailResponse>builder()
                .code(1000)
                .message("Lấy chi tiết bài làm thành công")
                .result(result)
                .build();
    }

    @PostMapping("/attempts/{attemptId}/unlock")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_ATTEMPT_UNLOCK + "')") // Cần quyền Update
    public ApiResponse<Void> unlockResult(
            @PathVariable Long attemptId,
            @RequestBody @Valid DiscUnlockResultRequest request) {

        discTestService.unlockResult(attemptId, request);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã mở khóa kết quả " + request.getLevel() + " cho user")
                .build();
    }

    @GetMapping("/templates/{id}/share-link")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_SHARE + "')")
    public ApiResponse<Map<String, String>> getShareLink(@PathVariable Long id) {
        // 1. Cấu hình Domain Frontend (Nên lấy từ application.properties)
//        // 1. Cấu hình Frontend URL (Lấy từ properties)
//        String frontendBaseUrl = "https://goalin.com/disc/invite";
        String frontendBaseUrl = "http://localhost:5173/disc/invite";

        // 2. Lấy token từ Service
        String token = discTestService.getShareToken(id);

        // 3. Tạo Full URL mới
//        String newFullUrl = frontendBaseUrl + "?token=" + newToken;
        String fullUrl = frontendBaseUrl + "/" + token;

        // 4. Tạo QR Code (Size 300x300)
        String qrBase64 = qrCodeService.generateQRCode(fullUrl, 300, 300);
        String qrImageSrc = (qrBase64 != null) ? "data:image/png;base64," + qrBase64 : null;

        return ApiResponse.<Map<String, String>>builder()
                .code(1000)
                .message("Lấy link chia sẻ thành công")
                .result(Map.of(
                        "token", token,
                        "url", fullUrl,
                        "qrCode", qrImageSrc // Frontend chỉ cần gán vào <img src="...">
                ))
                .build();
    }

    @PutMapping("/templates/{id}/regenerate-token")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_SHARE + "')") // Cần quyền UPDATE thay vì VIEW
    public ApiResponse<Map<String, String>> regenerateToken(@PathVariable Long id) {
        // 1. Cấu hình Frontend URL (Lấy từ properties)
//        String frontendBaseUrl = "https://goalin.com/disc/invite";
        String frontendBaseUrl = "http://localhost:5173/disc/invite";


        // 2. Gọi Service làm mới token
        String newToken = discTestService.regenerateShareToken(id);

        // 3. Tạo Full URL mới
//        String newFullUrl = frontendBaseUrl + "?token=" + newToken;
        String newFullUrl = frontendBaseUrl + "/" + newToken;


        // 4. Tạo QR Code mới cho link mới
        String qrBase64 = qrCodeService.generateQRCode(newFullUrl, 300, 300);
        String qrImageSrc = (qrBase64 != null) ? "data:image/png;base64," + qrBase64 : null;

        return ApiResponse.<Map<String, String>>builder()
                .code(1000)
                .message("Đã làm mới mã truy cập. Link cũ đã bị vô hiệu hóa.")
                .result(Map.of(
                        "token", newToken,
                        "url", newFullUrl,
                        "qrCode", qrImageSrc
                ))
                .build();
    }

    @GetMapping("/templates/{id}/questions")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_VIEW + "')") // Cần quyền UPDATE thay vì VIEW
    public ApiResponse<List<DiscQuestionResponse>> getQuestions(@PathVariable Long id) {
        List<DiscQuestionResponse> result = discTestService.getQuestionsByTemplateId(id);

        return ApiResponse.<List<DiscQuestionResponse>>builder()
                .code(1000)
                .message("Lấy danh sách câu hỏi thành công")
                .result(result)
                .build();
    }

    @GetMapping("/reports")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_REPORT_VIEW_QUEUE + "')")
    public ApiResponse<Page<DiscReportListResponse>> getReports(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,      // <-- THÊM MỚI
            @RequestParam(required = false) String fromDate,     // <-- THÊM MỚI
            @RequestParam(required = false) String toDate,       // <-- THÊM MỚI
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @CurrentUser User user
    ) {
        // Truyền thêm 3 tham số mới vào Service
        var result = discTestService.getReports(status, keyword, fromDate, toDate, page, size, user.getId());

        return ApiResponse.<Page<DiscReportListResponse>>builder()
                .result(result)
                .build();
    }

    @GetMapping("/reports/{reportId}")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_REPORT_VIEW_DETAIL + "')")
    public ApiResponse<AdminDiscReportDetailResponse> getReportDetail(@PathVariable Long reportId) {
        var result = discTestService.getReportDetail(reportId);

        return ApiResponse.<AdminDiscReportDetailResponse>builder()
                .result(result)
                .build();
    }

    @PutMapping("/reports/{reportId}")
    @PreAuthorize("hasAnyAuthority('" + DiscPermissions.DISC_REPORT_EDIT_DRAFT + "', '" + DiscPermissions.DISC_REPORT_PUBLISH + "')")
    public ApiResponse<String> updateReport(
            @PathVariable Long reportId,
            @RequestBody AdminUpdateReportRequest request,
            @CurrentUser User admin // Lấy thông tin Admin đang đăng nhập
    ) {
        // Gọi service
        discTestService.updateReport(reportId, request, admin.getId());

        String message = "save_draft".equalsIgnoreCase(request.getAction())
                ? "Đã lưu bản nháp thành công."
                : "Đã xuất bản báo cáo và gửi email cho người dùng.";

        return ApiResponse.<String>builder()
                .message(message)
                .build();
    }

    @PostMapping("/reports/{reportId}/regenerate")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_REPORT_REGENERATE + "')")
    public ApiResponse<String> regenerateReport(@PathVariable Long reportId) {

        discTestService.regenerateReport(reportId);

        return ApiResponse.<String>builder()
                .message("Đã yêu cầu AI tạo lại nội dung. Vui lòng đợi trong giây lát.")
                .build();
    }

    @PostMapping("/reports/{reportId}/acquire-lock")
    @PreAuthorize("hasAnyAuthority('" + DiscPermissions.DISC_REPORT_EDIT_DRAFT + "', '" + DiscPermissions.DISC_REPORT_PUBLISH + "')")
    public ApiResponse<String> acquireLock(
            @PathVariable Long reportId,
            @CurrentUser User admin // Dùng Annotation chuẩn của bạn
    ) {
        // Gọi service
        discTestService.acquireLock(reportId, admin.getId());

        return ApiResponse.<String>builder()
                .message("Đã khóa báo cáo. Bạn có thể chỉnh sửa.")
                .build();
    }

    // 2. API NHẢ KHÓA (Khi thoát trang hoặc Lưu xong)
    @PostMapping("/reports/{reportId}/release-lock")
    @PreAuthorize("hasAnyAuthority('" + DiscPermissions.DISC_REPORT_EDIT_DRAFT + "', '" + DiscPermissions.DISC_REPORT_PUBLISH + "')")
    public ApiResponse<String> releaseLock(
            @PathVariable Long reportId,
            @CurrentUser User admin
    ) {
        // Gọi service release
        discTestService.releaseLock(reportId, admin.getId());

        return ApiResponse.<String>builder()
                .message("Đã mở khóa báo cáo.")
                .build();
    }

    @DeleteMapping("/templates/{templateId}")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_DELETE + "')")
    public ApiResponse<Void> deleteTemplate(@PathVariable Long templateId) {
        discTestService.deleteTemplate(templateId);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã xóa vĩnh viễn đề thi nháp")
                .build();
    }

}