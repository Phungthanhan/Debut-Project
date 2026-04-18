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
//    @PreAuthorize("hasAuthority('SUPER_ADMIN')") // Phân quyền tùy dự án
    public ResponseEntity<ApiResponse> createTerm(@RequestBody CreateTermRequest request, @CurrentUser User currentUser) {
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Tạo điều khoản thành công")
                .result(termService.createTerm(request, currentUser))
                .build());
    }

    // --- API PUBLIC / HỌC VIÊN ---
// Thêm hàm GET này ngay bên dưới hàm POST /admin
    @GetMapping("/admin")
//    @PreAuthorize("hasAuthority('SUPER_ADMIN')") // Hoặc quyền tương ứng của dự án bạn
    public ResponseEntity<ApiResponse> getTermsList(@RequestParam TermType type) {
        return ResponseEntity.ok(ApiResponse.builder()
                .result(termService.getAllByType(type))
                .build());
    }
    // 1. Lấy nội dung Điều khoản đang áp dụng
    @GetMapping("/active")
    public ResponseEntity<ApiResponse> getActiveTerm(
            @RequestParam TermType type,
            @RequestParam(required = false) Long referenceId) {
        return ResponseEntity.ok(ApiResponse.builder()
                .result(termService.getActiveTerm(type, referenceId).orElse(null))
                .build());
    }

    // 2. Học viên bấm đồng ý
    @PostMapping("/{termId}/accept")
    public ResponseEntity<ApiResponse> acceptTerm(
            @PathVariable Long termId,
            @CurrentUser User currentUser,
            HttpServletRequest request) {

        String ipAddress = request.getRemoteAddr(); // Lấy IP để làm bằng chứng pháp lý
        termService.acceptTerm(termId, currentUser, ipAddress);

        return ResponseEntity.ok(ApiResponse.builder().message("Đã xác nhận đồng ý điều khoản").build());
    }

    // 3. Kiểm tra xem Học viên đã đồng ý Điều khoản mới nhất chưa (Dùng để chặn màn hình)
    @GetMapping("/check-acceptance")
    public ResponseEntity<ApiResponse> checkAcceptance(
            @RequestParam TermType type,
            @RequestParam(required = false) Long referenceId,
            @CurrentUser User currentUser) {

        boolean isAccepted = termService.checkUserAcceptedActiveTerm(currentUser, type, referenceId);
        return ResponseEntity.ok(ApiResponse.builder().result(isAccepted).build());
    }
}
