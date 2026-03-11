// Đường dẫn: src/main/java/org/example/goalinproject/finance/controller/StudentFinanceController.java
package org.example.goalinproject.finance.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.finance.dto.StudentTransactionDto;
import org.example.goalinproject.finance.service.StudentFinanceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/student/finance")
@RequiredArgsConstructor
public class StudentFinanceController {

    private final StudentFinanceService studentFinanceService;

    // Yêu cầu user phải đăng nhập (Có Role STUDENT)
    @GetMapping("/my-history")
    public ResponseEntity<?> getMyTransactionHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails currentUser) { // Tùy Custom UserDetails của Khang để lấy ID

        // BÓC TÁCH BẢO MẬT: Lấy ID trực tiếp từ Token đã giải mã
        Long currentUserId = extractUserId(currentUser);

        // Giới hạn size tối đa để chống Frontend truyền size = 1,000,000 làm sập DB
        int safeSize = Math.min(size, 50);

        Page<StudentTransactionDto> result = studentFinanceService
                .getMySuccessfulTransactions(currentUserId, PageRequest.of(page, safeSize));

        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Lấy lịch sử giao dịch thành công")
                .result(result)
                .build());
    }

    // Hàm giả lập việc bóc userId từ UserDetails (Khang thay bằng logic thực tế của dự án)
    private Long extractUserId(UserDetails userDetails) {
        // Ví dụ: return ((CustomUserDetails) userDetails).getId();
        return 1L;
    }
}