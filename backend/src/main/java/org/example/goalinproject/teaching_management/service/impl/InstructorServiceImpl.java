package org.example.goalinproject.teaching_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.response.PageResponse;
import org.example.goalinproject.class_service_management.enums.ECoachingStatus;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.teaching_management.dto.request.AvailabilityRequest;
import org.example.goalinproject.teaching_management.dto.request.CancelClassRequest;
import org.example.goalinproject.teaching_management.dto.request.ConfirmClassRequest;
import org.example.goalinproject.teaching_management.service.InstructorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InstructorServiceImpl implements InstructorService {
    private final InstructorAvailabilityRepository availabilityRepo;
    private final CoachingSessionRepository coachingRepo;
    private final NotificationRepository notificationRepo;
    private final UserRepository userRepo;
    private final InstructorProfileRepository  instructorRepo;

    // Helper: Lấy User đang đăng nhập
    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepo.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }

    // API 1: Đăng ký lịch rảnh
    @Override
    @Transactional
    public void registerAvailability(AvailabilityRequest req) {
        User instructor = getCurrentUser();
        InstructorProfile profile = instructorRepo.findByUserId(instructor.getId())
                .orElseThrow(() -> new RuntimeException("Bạn chưa có hồ sơ giảng viên!"));

        List<InstructorAvailability> list = new ArrayList<>();

        for (AvailabilityRequest.TimeSlot slot : req.getSlots()) {
            LocalDateTime newStart = slot.getStartTime();
            LocalDateTime newEnd = slot.getEndTime();

            list.add(InstructorAvailability.builder()
                    .instructorId(profile.getId())
                    .startTime(newStart)
                    .endTime(newEnd)
                    .isLocked(false)
                    .build());
        }
        availabilityRepo.saveAll(list);
    }

    // API 2: Xem lịch dạy cá nhân
    @Override
    public List<CoachingSession> getMyCalendar(LocalDateTime start, LocalDateTime end) {
        User instructor = getCurrentUser();
        return coachingRepo.findByInstructorIdAndDateRange(instructor.getId(), start, end);
    }

    // API 3: Xác nhận nhận lớp
    @Override
    @Transactional
    public void confirmAssignment(ConfirmClassRequest req) {
        User instructor = getCurrentUser();
        CoachingSession session = coachingRepo.findById(req.getSessionId())
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        if (!instructor.getId().equals(session.getInstructorId())) {
            throw new RuntimeException("Bạn không được phân công lớp này!");
        }

        if (req.isAccepted()) {
            session.setStatus(ECoachingStatus.SCHEDULED); // GV đồng ý -> Lên lịch
        } else {
            session.setInstructorId(null); // GV từ chối -> Gỡ GV ra
            session.setStatus(ECoachingStatus.DRAFT); // Về trạng thái chờ xếp
        }
        coachingRepo.save(session);
    }

    // API 4: Xin hủy buổi dạy
    @Override
    @Transactional
    public void requestCancel(CancelClassRequest req) {
        User instructor = getCurrentUser();
        CoachingSession session = coachingRepo.findById(req.getSessionId())
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        if (!instructor.getId().equals(session.getInstructorId())) {
            throw new RuntimeException("Lớp này không phải của bạn!");
        }

        // Logic check giờ (Ví dụ: phải báo trước 2 tiếng)
        if (session.getStartTime().isBefore(LocalDateTime.now().plusHours(2))) {
            throw new RuntimeException("Không thể hủy sát giờ (cần báo trước 2 tiếng)!");
        }

        session.setStatus(ECoachingStatus.CANCELED);
        session.setCancelReason("GV hủy: " + req.getReason());
        coachingRepo.save(session);

        // TODO: Đoạn này nên tạo Notification gửi cho học viên
    }

    // API 5: Nhận thông báo
    @Override
    public PageResponse<Notification> getMyNotifications(int page, int size) {
        User user = getCurrentUser();
        Page<Notification> pageData = notificationRepo.findByUserIdOrderByCreatedAtDesc(
                user.getId(),
                PageRequest.of(page - 1, size)
        );

        return PageResponse.<Notification>builder()
                .content(pageData.getContent())
                .pageNo(page)
                .pageSize(size)
                .totalElements(pageData.getTotalElements())
                .totalPages(pageData.getTotalPages())
                .build();
    }
    public boolean isInstructorAvailable(Long instructorProfileId, LocalDateTime start, LocalDateTime end) {
        List<InstructorAvailability> validSlots = availabilityRepo.findAvailableSlots(
                instructorProfileId,
                start,
                end
        );

        // Nếu list không rỗng => Có slot thỏa mãn => Giảng viên rảnh
        return !validSlots.isEmpty();
    }
}
