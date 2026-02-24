package org.example.goalinproject.lecturer_profiles.controller;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.lecturer_profiles.dto.request.LecturerUpdateRequest;
import org.example.goalinproject.lecturer_profiles.dto.response.InstructorProfileResponse;
import org.example.goalinproject.lecturer_profiles.service.LecturerService;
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
            InstructorProfileResponse response = lecturerService.getCurrentLecturerProfile();
            return ResponseEntity.ok(new DataWrapper<>(response));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(404).body(new ErrorResponse(e.getMessage()));
        }
    }

    // 2. API Cập nhật thông tin (PUT)
    @PutMapping("/profile")
    public ApiResponse<InstructorProfileResponse> updateProfile(@RequestBody LecturerUpdateRequest request) {
        lecturerService.updateProfile(request);
        InstructorProfileResponse response = lecturerService.getCurrentLecturerProfile();

        return ApiResponse.<InstructorProfileResponse>builder()
                .code(1000)
                .result(response)
                .build();
    }
    @Data
    @AllArgsConstructor
    static class DataWrapper<T> { private T data; }

    @Data
    @AllArgsConstructor
    static class ErrorResponse { private String message; }
}
