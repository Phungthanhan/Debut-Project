package org.example.goalinproject.lecturer_profiles.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.InstructorProfile;
import org.example.goalinproject.lecturer_profiles.dto.request.LecturerUpdateRequest;
import org.example.goalinproject.lecturer_profiles.dto.response.InstructorProfileResponse;
import org.example.goalinproject.lecturer_profiles.service.LecturerService;
import org.example.goalinproject.repository.InstructorProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LecturerServiceImpl implements LecturerService {
    private final InstructorProfileRepository instructorProfileRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();


    @Override
    public InstructorProfileResponse getCurrentLecturerProfile() {
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        InstructorProfile profile = instructorProfileRepository.findByUser_Email(currentEmail)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ: " + currentEmail));

        List<Map<String, Object>> certList = new ArrayList<>();

        if (profile.getCertificates() != null && !profile.getCertificates().isEmpty()) {
            try {
                certList = objectMapper.readValue(
                        profile.getCertificates(),
                        new TypeReference<List<Map<String, Object>>>() {
                        }
                );
            } catch (Exception e) {
                System.err.println("Lỗi parse JSON: " + e.getMessage());
                certList = new ArrayList<>();
            }
        }

        return InstructorProfileResponse.builder()
                .fullName(profile.getFullName())
                .email(profile.getUser().getEmail())
                .phone(profile.getPhone())
                .cvUrl(profile.getCvUrl())
                .avatar(profile.getAvatar())
                .address(profile.getAddress())
                .certificates(certList)
                .status(profile.getTeachingStatus() != null ? profile.getTeachingStatus().name() : null)
                .rating(profile.getInternalRatingScore() != null ? profile.getInternalRatingScore() : BigDecimal.ZERO)
                .joinDate(profile.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public InstructorProfile updateProfile(LecturerUpdateRequest request) {
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        InstructorProfile profile = instructorProfileRepository.findByUser_Email(currentEmail)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        if (request.getFullName() != null) profile.setFullName(request.getFullName());
        if (request.getPhone() != null) profile.setPhone(request.getPhone());
        if (request.getAddress() != null) profile.setAddress(request.getAddress());
        if (request.getCvUrl() != null) profile.setCvUrl(request.getCvUrl());
        if (request.getAvatar() != null) profile.setAvatar(request.getAvatar());
        if (request.getCertificates() != null) {
            try {
                String certString = objectMapper.writeValueAsString(request.getCertificates());
                profile.setCertificates(certString);
            } catch (Exception e) {
                e.printStackTrace();
                profile.setCertificates("[]");
            }
        }
        return instructorProfileRepository.save(profile);
    }

    @Override
    public List<InstructorProfileResponse> getAllActiveLecturers() {
        // Sử dụng hàm đã sửa ở Repository
        return instructorProfileRepository.findAllActiveLecturers().stream()
                .map(lecturer -> InstructorProfileResponse.builder()
                        .id(lecturer.getId())
                        .fullName(lecturer.getFullName())
                        // Entity dùng 'expertise', map vào 'title' của DTO nếu cần
                        .title(lecturer.getExpertise())
                        // Entity dùng 'avatar', map vào 'avatarUrl' của DTO
                        .avatar(lecturer.getAvatar())
                        .bio(lecturer.getBio())
                        .rating(BigDecimal.valueOf(lecturer.getInternalRatingScore() != null ?
                                lecturer.getInternalRatingScore().doubleValue() : 0.0))
                        .build())
                .collect(Collectors.toList());
    }

}
