package org.example.goalinproject.interaction_feedback.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.ClassParticipation;
import org.example.goalinproject.interaction_feedback.dto.response.MyEnrollmentResponse;
import org.example.goalinproject.interaction_feedback.dto.response.ProgramResponse;
import org.example.goalinproject.interaction_feedback.service.CommunityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static io.jsonwebtoken.Jwts.builder;

@RestController
@RequestMapping("/community")
@RequiredArgsConstructor
public class CommunityController {
    private final CommunityService service;

    @GetMapping("/programs")
    public ApiResponse<List<ProgramResponse>> getAllPrograms() {
        return ApiResponse.<List<ProgramResponse>>builder()
                .result(service.getPrograms())
                .build();
    }

    @GetMapping("/programs/{programId}")
    public ApiResponse<ClassEntity> getProgramDetail(@PathVariable Long programId) {
        return ApiResponse.<ClassEntity>builder().result(service.getProgramDetail(programId)).build();
    }

    @GetMapping("/programs/{programId}/enrollment-status")
    public ApiResponse<String> checkStatus(@PathVariable Long programId) {
        return ApiResponse.<String>builder().result(service.checkEnrollmentStatus(programId)).build();
    }

    @PostMapping("/enroll")
    public ApiResponse<ClassParticipation> enroll(@RequestBody Map<String, Long> payload) {
        return ApiResponse.<ClassParticipation>builder().result(service.enroll(payload.get("programId"))).build();
    }

    @PostMapping("/enrollments/{enrollmentId}/cancel")
    public ApiResponse<Void> cancel(@PathVariable Long enrollmentId) {
        service.cancelEnrollment(enrollmentId);
        return ApiResponse.<Void>builder().message("Đã hủy").build();
    }

    @GetMapping("/enrollments/me")
    public ApiResponse<List<MyEnrollmentResponse>> getMyEnrollments() {
        return ApiResponse.<List<MyEnrollmentResponse>>builder()
                .result(service.getMyEnrollments())
                .build();
    }
}
