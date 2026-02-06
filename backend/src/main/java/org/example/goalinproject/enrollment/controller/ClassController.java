package org.example.goalinproject.enrollment.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.enrollment.service.impl.ClassServiceImpl;
import org.example.goalinproject.entity.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/classes")
@RequiredArgsConstructor
public class ClassController {

    private final ClassServiceImpl classService;

    // API-043: Vào lớp học (Trigger điểm danh & Lấy link)
    // Method POST là chuẩn nhất vì có side-effect (ghi DB điểm danh)
    @PostMapping("/{id}/join")
    public ResponseEntity<?> joinClass(
            @PathVariable Long id,
            @CurrentUser User currentUser
    ) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Điểm danh thành công. Đang chuyển hướng vào lớp...")
                .result(classService.joinClass(id, currentUser))
                .build());
    }
}