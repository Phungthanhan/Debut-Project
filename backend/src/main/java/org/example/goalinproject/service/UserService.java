package org.example.goalinproject.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.dto.response.UserResponse;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.exceptions.AppException;
import org.example.goalinproject.exceptions.ErrorCode;
import org.example.goalinproject.repository.InstructorApplicationRepository;
import org.example.goalinproject.repository.InstructorProfileRepository;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final InstructorApplicationRepository instructorApplicationRepository;

    public UserResponse getMyInfo() {
        // 1. Lấy email từ SecurityContext (Token đã giải mã)
        var context = SecurityContextHolder.getContext();
        String email = context.getAuthentication().getName();

        // 2. Tìm User gốc (Error: 404 nếu không thấy - trường hợp hãn hữu)
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        // 3. Khởi tạo Response cơ bản
        var response = UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .status(user.getStatus().name())
                .roles(user.getRoles().stream()
                        .map(Role::getName)
                        .collect(Collectors.toSet()))
                .authProvider((user.getPassword() == null || user.getPassword().isEmpty()) ? "GOOGLE" : "LOCAL")
                .build();

        // 4. Kiểm tra Role để lấy thông tin chi tiết (Profile)
        Set<String> roles = response.getRoles();

        if (roles.contains("STUDENT")) {
            // === LOGIC CHO STUDENT ===
            StudentProfiles profile = studentProfileRepository.findByUserId(user.getId())
                    .orElse(null);

            if (profile != null) {
                response.setFullName(profile.getFullName()); // Lấy tên từ bảng Profile

                // Map thông tin phụ vào object profile
                // (Ở đây mình dùng Map hoặc tạo DTO nhỏ, ví dụ này dùng DTO nặc danh cho nhanh)
                response.setProfile(new Object() {
                    public String phone = profile.getPhone();
                    // public String studentCode = profile.getStudentCode(); // Nếu có
                });
            }
        }
        else if (roles.contains("INSTRUCTOR")) {
            // === LOGIC CHO INSTRUCTOR ===
            // A. Lấy thông tin cá nhân từ Profile
            InstructorProfile profile = instructorProfileRepository.findByUserId(user.getId())
                    .orElse(null);

            if (profile != null) {
                response.setFullName(profile.getFullName());
            }

            // B. Lấy trạng thái hồ sơ từ Application
            InstructorApplication application = instructorApplicationRepository.findByUserId(user.getId())
                    .orElse(null);

            if (application != null) {
                response.setApplicationStatus(String.valueOf(application.getStatus()));
            }
        }

        // Fallback: Nếu không tìm thấy profile (lỗi data), set tên mặc định hoặc null
        if (response.getFullName() == null) {
            response.setFullName("Unknown User");
        }

        return response;
    }
}