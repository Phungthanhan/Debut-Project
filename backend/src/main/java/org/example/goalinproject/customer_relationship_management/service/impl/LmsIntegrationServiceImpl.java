package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.service.LmsIntegrationService;
import org.example.goalinproject.entity.Role;
import org.example.goalinproject.entity.StudentProfiles;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.RoleRepository;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.example.goalinproject.repository.UserRepository;
import org.example.goalinproject.user.enums.StudentStatus;
import org.example.goalinproject.user.enums.UserStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class LmsIntegrationServiceImpl implements LmsIntegrationService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final PasswordEncoder passwordEncoder;
    // Thêm RoleRepository vào để lấy quyền STUDENT
    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public Long convertLeadToStudent(String fullName, String phone, String email) {

        // 1. Kiểm tra xem học sinh có tự đăng ký trước đó chưa?
        // Nếu tìm thấy User theo Email hoặc SĐT, trả về ID luôn, không tạo mới nữa.
        var existingUser = userRepository.findUserByEmailOrPhone(email != null ? email : phone);
        if (existingUser.isPresent()) {
            return existingUser.get().getId();
        }

        // 2. Nếu chưa có, tiến hành tạo mới
        String finalEmail = (email != null && !email.isEmpty())
                ? email
                : "hv_" + phone + "@goalin.edu.vn";

        // Tìm Role STUDENT trong DB
        Role studentRole = roleRepository.findByName("STUDENT")
                .orElseThrow(() -> new RuntimeException("Lỗi hệ thống: Không tìm thấy quyền STUDENT"));

        // 3. Tạo User và GÁN ROLE
        User newUser = User.builder()
                .email(finalEmail)
                .password(passwordEncoder.encode("Goalin@123"))
                .status(UserStatus.ACTIVE)
                .mustChangePassword(true)
                .roles(new HashSet<>(Collections.singletonList(studentRole))) // 🌟 ĐÃ SET ROLE Ở ĐÂY
                .build();

        newUser = userRepository.save(newUser);

        // 4. Tạo Profile
        StudentProfiles profile = StudentProfiles.builder()
                .user(newUser)
                .fullName(fullName)
                .phone(phone)
                .status(StudentStatus.ACTIVE) // Set trạng thái học viên đang hoạt động
                .build();
        studentProfileRepository.save(profile);

        return newUser.getId();
    }
}