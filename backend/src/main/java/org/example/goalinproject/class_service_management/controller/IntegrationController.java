package org.example.goalinproject.class_service_management.controller;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.GenerateMeetRequest;
import org.example.goalinproject.class_service_management.dto.request.MeetingInfoRequest;
import org.example.goalinproject.common.gg_meet.GoogleMeetService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/integrations")
@RequiredArgsConstructor
public class IntegrationController {
    private final GoogleMeetService googleOAuthService;
    private final UserRepository userRepo;

    @PostMapping("/generate-meet")
    public ApiResponse<MeetingInfoRequest> generateMeetLink(@RequestBody(required = false) GenerateMeetRequest request) {
        try {
            String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
            User admin = userRepo.findByEmail(currentEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            String classTitle = "Lớp Coaching (Chưa có tên)";
            LocalDateTime startTime = java.time.LocalDateTime.now();
            LocalDateTime endTime = java.time.LocalDateTime.now().plusHours(1);

            if (request != null) {
                if (request.getTitle() != null && !request.getTitle().isEmpty()) {
                    classTitle = request.getTitle();
                }
                if (request.getStartTime() != null) startTime = request.getStartTime();
                if (request.getEndTime() != null) endTime = request.getEndTime();
            }

            // 🌟 ĐÃ SỬA: Truyền 5 tham số
            MeetingInfoRequest meetingInfo = googleOAuthService.createMeetingForAdmin(
                    admin.getId(),
                    classTitle,
                    new java.util.ArrayList<>(),
                    startTime,
                    endTime
            );

            if (meetingInfo == null || meetingInfo.getLink() == null) {
                throw new RuntimeException("Không tạo được link Google Meet. Vui lòng thử lại.");
            }

            return ApiResponse.<MeetingInfoRequest>builder().result(meetingInfo).build();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi hệ thống: " + e.getMessage());
        }
    }
}
