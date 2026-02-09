package org.example.goalinproject.user.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.InstructorApplicationRepository;
import org.example.goalinproject.repository.InstructorProfileRepository;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.example.goalinproject.repository.UserRepository;
import org.example.goalinproject.user.dto.response.UserResponse;
import org.example.goalinproject.user.service.UserService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final InstructorApplicationRepository instructorApplicationRepository;

    @Override
    public UserResponse getMyInfo(User user) {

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
            handleStudentProfile(user, response);
        }
        else if (roles.contains("INSTRUCTOR")) {
            handleInstructorProfile(user, response);
        }

        // Fallback: Nếu không tìm thấy profile
        if (response.getFullName() == null) {
            response.setFullName("Unknown User");
        }

        return response;
    }

    /**
     * Hỗ trợ tách logic xử lý profile Student để method chính gọn hơn
     */
    private void handleStudentProfile(User user, UserResponse response) {
        studentProfileRepository.findByUserId(user.getId())
                .ifPresent(profile -> {
                    response.setFullName(profile.getFullName());
                    response.setAvatar(profile.getAvatar());
                    response.setProfile(new Object() {
                        public final String phone = profile.getPhone();
                    });
                });
    }

    /**
     * Hỗ trợ tách logic xử lý profile Instructor
     */
    private void handleInstructorProfile(User user, UserResponse response) {
        instructorProfileRepository.findByUserId(user.getId())
                .ifPresent(profile -> {
                    response.setFullName(profile.getFullName());
                    response.setPhone(profile.getPhone());
                    response.setAvatar(profile.getAvatar());
                    response.setDiscType(profile.getDiscType());
                });

        instructorApplicationRepository.findByUserId(user.getId())
                .ifPresent(application ->
                        response.setApplicationStatus(String.valueOf(application.getStatus()))
                );
    }

    @Override
    public List<User> findAllById(List<Long> userIds){
        return userRepository.findAllById(userIds);
    }

    @Override
    public User findById(Long id){
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public User findByEmail(String email){
        return userRepository.findByEmail(email).orElse(null);
    }

    @Override
    public Boolean existsById(Long id){
        return userRepository.existsById(id);
    }

    @Override
    public List<Long> findUserIdsByEmailContaining(String keyword){
        return userRepository.findUserIdsByEmailContaining(keyword);
    }
}
