package org.example.goalinproject.class_service_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.InviteWaitlistRequest;
import org.example.goalinproject.class_service_management.dto.request.JoinWaitlistRequest;
import org.example.goalinproject.class_service_management.service.impl.ClassWaitlistServiceImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/classes") // Hoặc /admin/classes tùy cấu hình security của bạn
@RequiredArgsConstructor
public class ClassWaitlistController {

    private final ClassWaitlistServiceImpl waitlistService;

    // API 1: Học viên đăng ký chờ (FE gọi)
    @PostMapping("/{classId}/waitlist")
    public ResponseEntity<?> joinWaitlist(@PathVariable Long classId, @RequestBody JoinWaitlistRequest request) {
        waitlistService.joinWaitlist(classId, request.getStudentId());
        return ResponseEntity.ok("Đã thêm vào danh sách chờ!");
    }

    // API 2: Admin lấy danh sách (FE Admin gọi)
    @GetMapping("/{classId}/waitlist")
    public ResponseEntity<?> getWaitlistByClass(@PathVariable Long classId) {
        return ResponseEntity.ok(waitlistService.getWaitlistByClass(classId));
    }

    // API 3: Admin gửi lời mời (FE Admin gọi)
    @PostMapping("/waitlist/invite")
    public ResponseEntity<?> inviteStudents(@RequestBody InviteWaitlistRequest request) {
        waitlistService.inviteStudents(request);
        return ResponseEntity.ok("Đã gửi lời mời thành công!");
    }

    // API 4: Giả lập khi Học viên thanh toán Waitlist thành công
    @PostMapping("/waitlist/{waitlistId}/pay-success")
    public ResponseEntity<?> confirmWaitlistPayment(@PathVariable Long waitlistId) {
        waitlistService.confirmWaitlistPayment(waitlistId);
        return ResponseEntity.ok("Thanh toán thành công! Học viên đã được tự động thêm vào lớp.");
    }
}