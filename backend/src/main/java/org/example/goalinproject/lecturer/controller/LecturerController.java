package org.example.goalinproject.lecturer.controller;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.InstructorProfile;
import org.example.goalinproject.lecturer.dto.request.LecturerUpdateRequest;
import org.example.goalinproject.lecturer.dto.response.LecturerProfileResponse;
import org.example.goalinproject.lecturer.service.LecturerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/lecturer")
public class LecturerController {
    @Autowired
    private LecturerService lecturerService;

    // 1. API Lấy thông tin (GET)
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        try {
            LecturerProfileResponse response = lecturerService.getCurrentLecturerProfile();
            // Wrap response vào structure chuẩn nếu cần, ở đây trả về thẳng DataWrapper như code cũ của bạn
            return ResponseEntity.ok(new DataWrapper<>(response));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(404).body(new ErrorResponse(e.getMessage()));
        }
    }

    // 2. API Cập nhật thông tin (PUT)
    // [QUAN TRỌNG] Thay đổi kiểu trả về từ InstructorProfile (Entity) -> LecturerProfileResponse (DTO)
    @PutMapping("/profile")
    public ApiResponse<LecturerProfileResponse> updateProfile(@RequestBody LecturerUpdateRequest request) {

        // Bước 1: Gọi Service để update xuống DB
        lecturerService.updateProfile(request);

        // Bước 2: Gọi lại Service để lấy DTO chuẩn (đã convert Certificates thành List)
        // Việc này giúp tránh lỗi ByteBuddy (do trả về Entity) và lỗi format JSON
        LecturerProfileResponse response = lecturerService.getCurrentLecturerProfile();

        return ApiResponse.<LecturerProfileResponse>builder()
                .code(1000)
                .result(response) // Trả về DTO, không trả về Entity
                .build();
    }

    // --- Các Class phụ trợ ---
    @Data
    @AllArgsConstructor
    static class DataWrapper<T> { private T data; }

    @Data
    @AllArgsConstructor
    static class ErrorResponse { private String message; }
}
