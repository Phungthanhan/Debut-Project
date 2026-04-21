package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.response.CoachAvailabilityResponse;
import org.example.goalinproject.coaching_group.service.CoachDashboardService;
import org.example.goalinproject.entity.InstructorAvailability;
import org.example.goalinproject.entity.InstructorProfile;
import org.example.goalinproject.repository.InstructorAvailabilityRepository;
import org.example.goalinproject.repository.InstructorProfileRepository;
import org.springframework.stereotype.Service;
import org.example.goalinproject.coaching_group.dto.request.AvailabilitySlotDto;
import org.example.goalinproject.coaching_group.dto.request.RegisterAvailabilityRequest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CoachDashboardServiceImpl implements CoachDashboardService {

    private final InstructorAvailabilityRepository availabilityRepository;
    private final InstructorProfileRepository instructorProfileRepository;

    @Override
    public List<CoachAvailabilityResponse> getAvailabilities(Long userId) {
        log.info("Fetching future availabilities for user id: {}", userId);

        // Fix: Bắt lỗi an toàn nếu chưa có Profile
        InstructorProfile profile = instructorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ giảng viên."));

        // Lấy tất cả lịch từ hiện tại trở về tương lai
        List<InstructorAvailability> availabilities = availabilityRepository
                .findFutureAvailabilities(profile.getId(), LocalDateTime.now());

        // Map sang DTO trả về cho Frontend
        return availabilities.stream().map(avail -> CoachAvailabilityResponse.builder()
                .id(avail.getId())
                .startTime(avail.getStartTime())
                .endTime(avail.getEndTime())
                .isLocked(avail.getIsLocked() != null ? avail.getIsLocked() : false)
                .reason(avail.getReason())
                .build()
        ).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Boolean registerAvailabilities(Long userId, RegisterAvailabilityRequest request) {
        log.info("User {} is registering new availabilities", userId);

        InstructorProfile profile = instructorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ giảng viên."));

        Long instructorId = profile.getId();

        if (request.getSlots() == null) {
            return false;
        }

        // --- ĐOẠN LOGIC MỚI: XÓA LỊCH CŨ TRONG TUẦN TRƯỚC KHI INSERT ---
        if (!request.getSlots().isEmpty()) {
            LocalDateTime minTime = request.getSlots().stream()
                    .map(AvailabilitySlotDto::getStartTime)
                    .min(LocalDateTime::compareTo)
                    .orElse(LocalDateTime.now());
            LocalDateTime maxTime = request.getSlots().stream()
                    .map(AvailabilitySlotDto::getEndTime)
                    .max(LocalDateTime::compareTo)
                    .orElse(LocalDateTime.now());

            // Gọi hàm xóa mới
            availabilityRepository.deleteByInstructorIdAndStartTimeBetween(instructorId, minTime, maxTime);
        }
        // -----------------------------------------------------------------

        // Fix: Gom list để SaveBatch 1 lần thay vì chọc DB nhiều lần trong vòng lặp
        List<InstructorAvailability> newAvailabilities = new ArrayList<>();

        for (AvailabilitySlotDto slot : request.getSlots()) {

            if (slot.getStartTime().isBefore(LocalDateTime.now())) {
                continue;
            }
            if (!slot.getStartTime().isBefore(slot.getEndTime())) {
                continue;
            }

            InstructorAvailability availability = new InstructorAvailability();
            availability.setInstructorId(instructorId);
            availability.setStartTime(slot.getStartTime());
            availability.setEndTime(slot.getEndTime());
            availability.setIsLocked(false);
            availability.setIsLocked(slot.getIsLocked() != null ? slot.getIsLocked() : false);
            availability.setReason(slot.getReason());

            newAvailabilities.add(availability);
        }

        // Lưu toàn bộ vào DB trong 1 câu lệnh
        if (!newAvailabilities.isEmpty()) {
            availabilityRepository.saveAll(newAvailabilities);
        }

        return true;
    }
}