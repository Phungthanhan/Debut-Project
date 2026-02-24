package org.example.goalinproject.teaching_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.teaching_management.dto.request.AvailabilityRequest;
import org.example.goalinproject.teaching_management.dto.request.CancelClassRequest;
import org.example.goalinproject.teaching_management.dto.request.ConfirmClassRequest;
import org.example.goalinproject.teaching_management.service.impl.InstructorServiceImpl;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
public class InstructorManagementController {
    private final InstructorServiceImpl instructorService;

    // 1. Đăng ký lịch rảnh
    @PostMapping("/schedule/availability")
    public ResponseEntity<?> registerAvailability(@RequestBody AvailabilityRequest req) {
        instructorService.registerAvailability(req);
        return ResponseEntity.ok(ApiResponse.success("Đăng ký lịch rảnh thành công"));
    }

    // 2. Xem lịch dạy cá nhân
    @GetMapping("/schedule/my-calendar")
    public ResponseEntity<?> getMyCalendar(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.atTime(23, 59, 59);
        return ResponseEntity.ok(ApiResponse.success(instructorService.getMyCalendar(start, end)));
    }

    // 3. GV xác nhận nhận lớp
    @PatchMapping("/schedule/assign-confirm")
    public ResponseEntity<?> confirmAssignment(@RequestBody ConfirmClassRequest req) {
        instructorService.confirmAssignment(req);
        return ResponseEntity.ok(ApiResponse.success(req.isAccepted() ? "Đã nhận lớp" : "Đã từ chối lớp"));
    }

    // 4. GV xin hủy buổi dạy
    @PostMapping("/schedule/request-cancel")
    public ResponseEntity<?> requestCancel(@RequestBody CancelClassRequest req) {
        instructorService.requestCancel(req);
        return ResponseEntity.ok(ApiResponse.success("Đã gửi yêu cầu hủy thành công"));
    }

    // 5. Nhận thông báo lớp
    @GetMapping("/notifications/class-updates")
    public ResponseEntity<?> getNotifications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(instructorService.getMyNotifications(page, size)));
    }
}
