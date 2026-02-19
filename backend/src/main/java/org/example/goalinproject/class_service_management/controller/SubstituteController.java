package org.example.goalinproject.class_service_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.CreateSubstituteRequest;
import org.example.goalinproject.class_service_management.service.SubstituteService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.SubstituteRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/substitute")
@RequiredArgsConstructor
public class SubstituteController {

    private final SubstituteService substituteService;

    // 1. Admin tạo yêu cầu tìm người dạy thay (Broadcast)
    @PostMapping("/request")
    public ResponseEntity<?> createRequest(@RequestBody CreateSubstituteRequest request) {
        SubstituteRequest result = substituteService.createAndBroadcastRequest(request);
        return ResponseEntity.ok(new ApiResponse<>(1000, "Đã gửi lời mời dạy thay thành công!", result));
    }

    // 2. Giảng viên bấm nút "Chấp nhận" (Accept)
    // URL ví dụ: /api/v1/substitute/accept?requestId=1&instructorId=5
    @PostMapping("/accept")
    public ResponseEntity<?> acceptRequest(
            @RequestParam Long requestId,
            @RequestParam Long instructorId) {

        try {
            substituteService.acceptRequest(requestId, instructorId);
            return ResponseEntity.ok(new ApiResponse<>(1000, "Chúc mừng! Bạn đã nhận lớp thành công.", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(9999, e.getMessage(), null));
        }
    }
}