package org.example.goalinproject.profiles_roles.controller;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.profiles_roles.dto.request.InstructorUpdateRequest;
import org.example.goalinproject.profiles_roles.dto.response.InstructorProfileResponse;
import org.example.goalinproject.profiles_roles.service.InstructorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/lecturer")
public class InstructorProfileController {
    @Autowired
    private InstructorService instructorService;

    // 1. API Lấy thông tin (GET)
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        try {
            InstructorProfileResponse response = instructorService.getCurrentLecturerProfile();
            return ResponseEntity.ok(new DataWrapper<>(response));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(404).body(new ErrorResponse(e.getMessage()));
        }
    }

    // 2. API Cập nhật thông tin (PUT)
    @PutMapping("/profile")
    public ApiResponse<InstructorProfileResponse> updateProfile(@RequestBody InstructorUpdateRequest request) {
        instructorService.updateProfile(request);
        InstructorProfileResponse response = instructorService.getCurrentLecturerProfile();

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
