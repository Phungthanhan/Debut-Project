package org.example.goalinproject.terms.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.terms.dto.request.CreateTermRequest;
import org.example.goalinproject.terms.enums.TermType;
import org.example.goalinproject.terms.service.TermOfServiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/terms")
@RequiredArgsConstructor
public class TermOfServiceController {
    private final TermOfServiceService termService;

    // --- API CHO ADMIN ---
    @PostMapping("/admin")
    public ResponseEntity<ApiResponse> createTerm(@RequestBody CreateTermRequest request, @CurrentUser User currentUser) {
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Tạo điều khoản thành công")
                .result(termService.createTerm(request, currentUser))
                .build());
    }

    @GetMapping("/admin")
    public ResponseEntity<ApiResponse> getTermsList(@RequestParam TermType type) {
        return ResponseEntity.ok(ApiResponse.builder()
                .result(termService.getAllByType(type))
                .build());
    }

    // --- API PUBLIC / HỌC VIÊN ---

    // 1. Lấy nội dung Điều khoản đang áp dụng
    @GetMapping("/active")
    public ResponseEntity<ApiResponse> getActiveTerm(@RequestParam TermType type) {
        // 🔥 Đã xóa bỏ referenceId
        return ResponseEntity.ok(ApiResponse.builder()
                .result(termService.getActiveTerm(type).orElse(null))
                .build());
    }

    // 2. Học viên bấm đồng ý
    @PostMapping("/{termId}/accept")
    public ResponseEntity<ApiResponse> acceptTerm(
            @PathVariable Long termId,
            @CurrentUser User currentUser,
            HttpServletRequest request) {

        String ipAddress = request.getRemoteAddr();
        termService.acceptTerm(termId, currentUser, ipAddress);

        return ResponseEntity.ok(ApiResponse.builder().message("Đã xác nhận đồng ý điều khoản").build());
    }

    // 3. Kiểm tra xem Học viên đã đồng ý Điều khoản mới nhất chưa (Dùng để chặn màn hình)
    @GetMapping("/check-acceptance")
    public ResponseEntity<ApiResponse> checkAcceptance(
            @RequestParam TermType type,
            @CurrentUser User currentUser) {
        // 🔥 Đã xóa bỏ referenceId
        boolean isAccepted = termService.checkUserAcceptedActiveTerm(currentUser, type);
        return ResponseEntity.ok(ApiResponse.builder().result(isAccepted).build());
    }

    @PutMapping("/admin/{termId}/activate")
    public ResponseEntity<ApiResponse> activateTerm(@PathVariable Long termId) {
        termService.activateTerm(termId);
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Đã chuyển đổi trạng thái áp dụng thành công")
                .build());
    }
}
