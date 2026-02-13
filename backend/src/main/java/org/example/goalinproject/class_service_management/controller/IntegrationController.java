package org.example.goalinproject.class_service_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.gg_meet.GoogleMeetService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/integrations")
@RequiredArgsConstructor
public class IntegrationController {
    private final GoogleMeetService googleOAuthService;
    private final UserRepository userRepo;

    @PostMapping("/generate-meet")
    public ApiResponse<String> generateMeetLink() {
        try {
            // 1. Lấy thông tin Admin/Nhân viên đang thao tác
            String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
            User admin = userRepo.findByEmail(currentEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // 2. Dùng Token của chính Admin này để tạo Meet
            String link = googleOAuthService.createMeetingForAdmin(admin.getId());

            if (link == null) {
                throw new RuntimeException("Không tạo được link. Vui lòng thử lại.");
            }

            return ApiResponse.<String>builder().result(link).build();

        } catch (Exception e) {
            e.printStackTrace();
            // Thông báo lỗi rõ ràng để Admin biết đường đi kết nối
            throw new RuntimeException("Lỗi: " + e.getMessage());
        }
    }
}
