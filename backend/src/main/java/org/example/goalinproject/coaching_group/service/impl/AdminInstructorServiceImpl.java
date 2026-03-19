package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.response.InstructorResponse;
import org.example.goalinproject.coaching_group.service.AdminInstructorService;
import org.example.goalinproject.entity.InstructorProfile;
import org.example.goalinproject.repository.InstructorProfileRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminInstructorServiceImpl implements AdminInstructorService {

    private final InstructorProfileRepository instructorProfileRepository;

    @Override
    public List<InstructorResponse> getAvailableInstructors() {
        log.info("Admin is fetching available instructors for class assignment.");

        // Lấy tất cả profile giảng viên
        // Bác có thể tối ưu bằng cách viết Query trong Repo:
        // findByTeachingStatusAndCanBeAssignedClassTrue("ACTIVE")
        List<InstructorProfile> allInstructors = instructorProfileRepository.findAll();
        log.info("All instructors fetched successfully.", allInstructors);
        return allInstructors.stream()
                // Lọc những người đang ACTIVE và được phép nhận lớp
                .filter(coach -> coach.getCanBeAssignedClass() != null && coach.getCanBeAssignedClass())
                .filter(coach -> coach.getTeachingStatus() != null && "ACTIVE".equalsIgnoreCase(coach.getTeachingStatus().toString()))
                .map(coach -> InstructorResponse.builder()
                        .id(coach.getId()) // ID này sẽ được lưu vào instructor_id của bảng classes
                        // Thêm vào Builder trong AdminInstructorServiceImpl.java
                        .fullName(coach.getFullName() != null ? coach.getFullName() : "Chưa cập nhật tên")
                        .email(coach.getUser().getEmail()) // 🔥 Thêm dòng này để FE tìm kiếm theo email
                        .discType(coach.getDiscType())
                        .build())
                .collect(Collectors.toList());
    }
}