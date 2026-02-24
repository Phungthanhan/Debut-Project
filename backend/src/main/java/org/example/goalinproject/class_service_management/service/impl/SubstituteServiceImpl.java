package org.example.goalinproject.class_service_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.CreateSubstituteRequest;
import org.example.goalinproject.class_service_management.enums.EInvitationStatus;
import org.example.goalinproject.class_service_management.enums.ESubstituteStatus;
import org.example.goalinproject.class_service_management.service.NotificationService;
import org.example.goalinproject.class_service_management.service.SubstituteService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubstituteServiceImpl implements SubstituteService {

    private final SubstituteRequestRepository requestRepository;
    private final SubstituteInvitationRepository invitationRepository;
    private final InstructorProfileRepository instructorRepository;
    private final ClassRepository classRepository;
    private final ClassScheduleRepository scheduleRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public SubstituteRequest createAndBroadcastRequest(CreateSubstituteRequest req) {
        // 1. Validate dữ liệu đầu vào
        if (!classRepository.existsById(req.getClassId())) {
            throw new RuntimeException("Lớp học không tồn tại");
        }

        // Cần lấy entity GV để check tồn tại (dù lưu ID nhưng vẫn cần check xem ID có thật ko)
        InstructorProfile original = instructorRepository.findById(req.getOriginalInstructorId())
                .orElseThrow(() -> new RuntimeException("Giảng viên cũ không tồn tại"));

        // 2. Tạo Request (Lưu ID)
        SubstituteRequest subRequest = SubstituteRequest.builder()
                .classId(req.getClassId()) // 🔥 SỬA: Lưu ID
                .scheduleId(req.getScheduleId())
                .originalInstructorId(original.getId()) // 🔥 SỬA: Lưu ID
                .status(ESubstituteStatus.PENDING)
                .bonusRate(req.getBonusRate() != null ? req.getBonusRate() : 1.0)
                .reason(req.getReason())
                .adminNote(req.getAdminNote())
                .createdAt(LocalDateTime.now())
                .expiresAt(req.getExpiresAt())
                .build();

        subRequest = requestRepository.save(subRequest);

        // 3. Tìm thời gian để lọc ứng viên
        LocalDateTime startTime, endTime;
        if (req.getScheduleId() != null) {
            ClassSchedule schedule = scheduleRepository.findById(req.getScheduleId())
                    .orElseThrow(() -> new RuntimeException("Buổi học không tồn tại"));
            startTime = schedule.getStartTime(); // Lưu ý: Đây có thể là UTC, cần convert nếu logic tìm ứng viên dùng giờ VN
            endTime = schedule.getEndTime();
        } else {
            startTime = LocalDateTime.now();
            endTime = LocalDateTime.now().plusDays(7);
        }

        // 4. Tìm ứng viên (Logic tìm GV rảnh không đổi)
        List<InstructorProfile> candidates = instructorRepository.findAvailableSubstitutes(
                startTime,
                endTime,
                req.getMinScore() != null ? req.getMinScore() : 80.0,
                original.getId()
        );

        if (candidates.isEmpty()) {
            throw new RuntimeException("Không tìm thấy giảng viên nào phù hợp!");
        }

        // 5. Tạo Lời mời & Bắn Noti
        // Lấy tên lớp để gửi mail cho đẹp
        String classTitle = classRepository.findById(req.getClassId()).map(ClassEntity::getTitle).orElse("Lớp không xác định");

        for (InstructorProfile candidate : candidates) {
            try {
                // Tạo Invitation (Lưu ID)
                SubstituteInvitation invitation = SubstituteInvitation.builder()
                        .requestId(subRequest.getId())  // 🔥 SỬA: Lưu ID
                        .instructorId(candidate.getId()) // 🔥 SỬA: Lưu ID
                        .status(EInvitationStatus.WAITING)
                        .sentAt(LocalDateTime.now())
                        .build();
                invitationRepository.save(invitation);

                if (candidate.getUser() != null) {
                    notificationService.sendSubstituteInvitation(
                            candidate.getUser(),
                            classTitle,
                            subRequest.getBonusRate(),
                            startTime
                    );
                }
            } catch (Exception e) {
                System.err.println("❌ Lỗi gửi mời GV ID " + candidate.getId() + ": " + e.getMessage());
            }
        }

        return subRequest;
    }

    @Override
    @Transactional
    public void acceptRequest(Long requestId, Long instructorId) {
        SubstituteRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Yêu cầu không tồn tại"));

        if (request.getStatus() != ESubstituteStatus.PENDING) {
            throw new RuntimeException("Yêu cầu này đã có người khác nhận hoặc đã hết hạn.");
        }

        if (request.getExpiresAt() != null && request.getExpiresAt().isBefore(LocalDateTime.now())) {
            request.setStatus(ESubstituteStatus.EXPIRED);
            requestRepository.save(request);
            throw new RuntimeException("Yêu cầu đã hết hạn.");
        }

        InstructorProfile hero = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new RuntimeException("Giảng viên không tồn tại"));

        // 1. Cập nhật Request thành công
        request.setStatus(ESubstituteStatus.MATCHED);
        request.setSubstituteInstructorId(hero.getId()); // 🔥 SỬA: Lưu ID
        requestRepository.save(request);

        // 2. Cập nhật trạng thái các lời mời
        // 🔥 QUAN TRỌNG: Phải dùng InvitationRepository để tìm vì không còn list trong Request
        List<SubstituteInvitation> allInvitations = invitationRepository.findByRequestId(requestId);

        for (SubstituteInvitation inv : allInvitations) {
            if (inv.getInstructorId().equals(instructorId)) { // So sánh ID
                inv.setStatus(EInvitationStatus.ACCEPTED);
                inv.setRespondedAt(LocalDateTime.now());
            } else {
                inv.setStatus(EInvitationStatus.MISSED);
            }
            invitationRepository.save(inv);
        }

        // 3. Cập nhật Giảng viên vào Lịch học hoặc Lớp học
        if (request.getScheduleId() != null) {
            ClassSchedule schedule = scheduleRepository.findById(request.getScheduleId())
                    .orElseThrow(() -> new RuntimeException("Lịch học không tồn tại"));

            schedule.setInstructorId(hero.getId()); // 🔥 SỬA: Lưu ID
            schedule.setOperatorStatus("CHANGED_INSTRUCTOR");
            scheduleRepository.save(schedule);
        } else {
            ClassEntity clazz = classRepository.findById(request.getClassId())
                    .orElseThrow(() -> new RuntimeException("Lớp không tồn tại"));

            clazz.setInstructorId(hero.getId()); // 🔥 SỬA: Lưu ID
            classRepository.save(clazz);
        }

        // 4. Cộng/Trừ điểm uy tín (Logic điểm giữ nguyên)
        BigDecimal currentScore = hero.getInternalRatingScore() != null ? hero.getInternalRatingScore() : BigDecimal.ZERO;
        hero.setInternalRatingScore(currentScore.add(new BigDecimal("10")));
        instructorRepository.save(hero);

        if (request.getOriginalInstructorId() != null) {
            instructorRepository.findById(request.getOriginalInstructorId()).ifPresent(badGuy -> {
                BigDecimal badScore = badGuy.getInternalRatingScore() != null ? badGuy.getInternalRatingScore() : BigDecimal.ZERO;
                badGuy.setInternalRatingScore(badScore.subtract(new BigDecimal("20")));
                instructorRepository.save(badGuy);
            });
        }
    }
}