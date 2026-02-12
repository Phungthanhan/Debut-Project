package org.example.goalinproject.lecturer_profiles.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.InstructorProfile;
import org.example.goalinproject.lecturer_profiles.dto.request.LecturerUpdateRequest;
import org.example.goalinproject.lecturer_profiles.dto.response.LecturerProfileResponse;
import org.example.goalinproject.lecturer_profiles.service.LecturerService;
import org.example.goalinproject.repository.InstructorProfileRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LecturerServiceIMPL implements LecturerService {

    private final InstructorProfileRepository instructorProfileRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public LecturerProfileResponse getCurrentLecturerProfile() {
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        InstructorProfile profile = instructorProfileRepository.findByUser_Email(currentEmail)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ: " + currentEmail));

        List<Map<String, Object>> certList = new ArrayList<>();

        if (profile.getCertificates() != null && !profile.getCertificates().isEmpty()) {
            try {
                certList = objectMapper.readValue(
                        profile.getCertificates(),
                        new TypeReference<List<Map<String, Object>>>() {}
                );
            } catch (Exception e) {
                System.err.println("Lỗi parse JSON: " + e.getMessage());
                certList = new ArrayList<>();
            }
        }

        return LecturerProfileResponse.builder()
                .fullName(profile.getFullName())
                .email(profile.getUser().getEmail())
                .phone(profile.getPhone())
                .cvUrl(profile.getCvUrl())
                .avatar(profile.getAvatar())
                // 🔥 FIX: Bỏ address vì Entity không còn field này
                // .address(profile.getAddress())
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

        // 🔥 FIX: Bỏ address
        // if (request.getAddress() != null) profile.setAddress(request.getAddress());

        if (request.getCvUrl() != null) profile.setCvUrl(request.getCvUrl());
        if (request.getAvatar() != null) profile.setAvatar(request.getAvatar());

        if (request.getCertificates() != null) {
            try {
                String certString = objectMapper.writeValueAsString(request.getCertificates());
                profile.setCertificates(certString);
            } catch (Exception e) {
                e.printStackTrace();
                // Nếu lỗi thì giữ nguyên hoặc set rỗng tùy logic, ở đây set rỗng để an toàn
                profile.setCertificates("[]");
            }
        }
        return instructorProfileRepository.save(profile);
    }
}