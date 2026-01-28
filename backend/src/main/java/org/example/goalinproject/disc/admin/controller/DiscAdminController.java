package org.example.goalinproject.disc.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.DiscPermissions; // Import Constant
import org.example.goalinproject.common.qrcode.QRCodeService;
import org.example.goalinproject.disc.admin.dto.request.*;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.admin.dto.response.*;
import org.example.goalinproject.disc.admin.service.DiscTestService;
import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscTestStatus;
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
    public ApiResponse<Map<String, Object>> createTemplate(@RequestBody @Valid CreateDiscTestRequest request) {

        DiscTest newTest = discTestService.createTemplate(request);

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
            @PathVariable Long templateId,
            @RequestBody @Valid UpdateDiscTestRequest request) {

        DiscTest updatedTest = discTestService.updateTemplate(templateId, request);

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
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_CREATE + "')")
        public ApiResponse<Map<String, Object>> cloneTemplate(
                // 2. Phải có ("id") ở đây và khớp tên với bên trên
                @PathVariable("templateId") Long id,

                @RequestBody(required = false) CloneDiscTestRequest request
        ) {
            String customCode = (request != null) ? request.getNewCode() : null;
            Map<String, Object> result = discTestService.cloneTemplate(id, customCode);

            return ApiResponse.<Map<String, Object>>builder()
                    .code(1000)
                    .result(result)
                    .message("Nhân bản thành công")
                    .build();
        }

    @PatchMapping("/templates/{templateId}/status")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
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
            @RequestParam(required = false) AccessLevel accessLevel
    ) {

        Page<DiscTestResponse> result = discTestService.getTemplates(page, limit, status, keyword, accessLevel);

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

    @PatchMapping("/templates/{templateId}/pricing")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE_PRO + "')")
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
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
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
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
    public ApiResponse<DiscImportResponse> importQuestions(
            @CurrentUser User user,
            @PathVariable Long templateId,
            @RequestParam("file") MultipartFile file) {

        DiscImportResponse result = discTestService.importQuestions(user, templateId, file);

        return ApiResponse.<DiscImportResponse>builder()
                .code(1000)
                .message("Import hoàn tất")
                .result(result)
                .build();
    }

    @GetMapping("/templates/{templateId}/attempts/stats") // Endpoint riêng cho thống kê
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_VIEW + "')")
    public ApiResponse<DiscTestStatsResponse> getTemplateStats(@PathVariable Long templateId) {

        DiscTestStatsResponse result = discTestService.getTemplateStats(templateId);

        return ApiResponse.<DiscTestStatsResponse>builder()
                .code(1000)
                .message("Lấy thống kê lượt làm bài thành công")
                .result(result)
                .build();
    }

    @GetMapping("/attempts") // Endpoint chung: /admin/disc/attempts
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_VIEW + "')")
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
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_VIEW + "')")
    public ApiResponse<DiscTestAttemptDetailResponse> getAttemptDetail(@PathVariable Long attemptId) {

        DiscTestAttemptDetailResponse result = discTestService.getAttemptDetail(attemptId);

        return ApiResponse.<DiscTestAttemptDetailResponse>builder()
                .code(1000)
                .message("Lấy chi tiết bài làm thành công")
                .result(result)
                .build();
    }

    @PostMapping("/attempts/{attemptId}/unlock")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')") // Cần quyền Update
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
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_VIEW + "')")
    public ApiResponse<Map<String, String>> getShareLink(@PathVariable Long id) {
        // 1. Cấu hình Domain Frontend (Nên lấy từ application.properties)
        String frontendBaseUrl = "https://goalin.com/disc/invite";

        // 2. Lấy token từ Service
        String token = discTestService.getShareToken(id);

        // 3. Tạo Full URL
        String fullUrl = frontendBaseUrl + "?token=" + token;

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
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')") // Cần quyền UPDATE thay vì VIEW
    public ApiResponse<Map<String, String>> regenerateToken(@PathVariable Long id) {
        // 1. Cấu hình Frontend URL (Lấy từ properties)
        String frontendBaseUrl = "https://goalin.com/disc/invite";

        // 2. Gọi Service làm mới token
        String newToken = discTestService.regenerateShareToken(id);

        // 3. Tạo Full URL mới
        String newFullUrl = frontendBaseUrl + "?token=" + newToken;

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
}