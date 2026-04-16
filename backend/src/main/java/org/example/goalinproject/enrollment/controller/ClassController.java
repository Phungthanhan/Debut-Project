package org.example.goalinproject.enrollment.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.RescheduleRequestDTO;
import org.example.goalinproject.class_service_management.service.ClassRegistrationService;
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
    private final ClassRegistrationService classRegistrationService;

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

    @PostMapping("/reschedule")
    public ResponseEntity<?> studentRescheduleClass(@RequestBody RescheduleRequestDTO request) {
        // 🔥 QUAN TRỌNG: Học viên tự đổi thì luôn ép isSystemAction = false
        // Để bắt nó phải đi qua trạm kiểm tra luật 24h và tối đa 2 lần của sếp!
        request.setSystemAction(false);

        classRegistrationService.rescheduleClass(request);
        return ResponseEntity.ok("Xin dời lịch học thành công!");
    }
}