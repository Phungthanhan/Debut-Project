package org.example.goalinproject.profiles_roles.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.StudentProfiles;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.profiles_roles.dto.request.StudentProfileUpdateRequest;
import org.example.goalinproject.profiles_roles.service.StudentService;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.example.goalinproject.repository.UserRepository;
import org.example.goalinproject.user.enums.StudentStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @Override
    @Transactional
    public void updateStudentProfile(Long userId, StudentProfileUpdateRequest request) {

        // Lấy user để map khóa ngoại (nếu cần tạo mới profile)
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản người dùng"));

        // Vì full_name và avatar nằm ở StudentProfiles, ta cập nhật tất cả vào đây
        StudentProfiles profile = studentProfileRepository.findByUserId(userId)
                .orElseGet(() -> {
                    StudentProfiles newProfile = new StudentProfiles();
                    newProfile.setUser(user);
                    newProfile.setCreatedAt(LocalDateTime.now());
                    newProfile.setStatus(StudentStatus.ACTIVE);
                    return newProfile;
                });

        // Gán tất cả các trường dữ liệu cập nhật
        if (request.getFullName() != null) profile.setFullName(request.getFullName());
        if (request.getAvatar() != null) profile.setAvatar(request.getAvatar());
        if (request.getPhone() != null) profile.setPhone(request.getPhone());
        if (request.getDateOfBirth() != null) profile.setDateOfBirth(request.getDateOfBirth());
        if (request.getSchoolName() != null) profile.setSchoolName(request.getSchoolName());
        if (request.getTargetType() != null) profile.setTargetType(request.getTargetType());

        profile.setUpdatedAt(LocalDateTime.now());

        studentProfileRepository.save(profile);
    }

    // 2. HÀM LOAD THÔNG TIN HỌC VIÊN (Nếu bạn cần API GET riêng)
    @Override
    public StudentProfiles getStudentProfile(Long userId) {
        return studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Chưa có thông tin hồ sơ học viên"));
    }
}
