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

        InstructorProfile original = instructorRepository.findById(req.getOriginalInstructorId())
                .orElseThrow(() -> new RuntimeException("Giảng viên cũ không tồn tại"));

        // 2. Tạo Request
        SubstituteRequest subRequest = SubstituteRequest.builder()
                .classId(req.getClassId())
                .scheduleId(req.getScheduleId())
                .originalInstructorId(original.getId())
                .status(ESubstituteStatus.PENDING)
                .reason(req.getReason())
                .adminNote(req.getAdminNote())
                .createdAt(LocalDateTime.now())
                .expiresAt(req.getExpiresAt())
                .build();

        subRequest = requestRepository.save(subRequest);

        // 3. Tìm thời gian
        LocalDateTime startTime, endTime;
        if (req.getScheduleId() != null) {
            ClassSchedule schedule = scheduleRepository.findById(req.getScheduleId())
                    .orElseThrow(() -> new RuntimeException("Buổi học không tồn tại"));
            startTime = schedule.getStartTime();
            endTime = schedule.getEndTime();
        } else {
            startTime = LocalDateTime.now();
            endTime = LocalDateTime.now().plusDays(7);
        }

        ClassEntity clazz = classRepository.findById(req.getClassId())
                .orElseThrow(() -> new RuntimeException("Lớp không tồn tại"));
        String classTitle = clazz.getTitle() != null ? clazz.getTitle() : "Lớp không xác định";

        // XÁC ĐỊNH DANH SÁCH ỨNG VIÊN
        List<InstructorProfile> candidates;

        if (req.getTargetInstructorId() != null) {
            InstructorProfile targetInstructor = instructorRepository.findById(req.getTargetInstructorId())
                    .orElseThrow(() -> new RuntimeException("Giảng viên được chỉ định không tồn tại!"));
            candidates = List.of(targetInstructor);
        } else {
            candidates = instructorRepository.findAvailableSubstitutes(
                    startTime,
                    endTime,
                    req.getMinScore() != null ? req.getMinScore() : 80.0,
                    original.getId(),
                    clazz.getServiceId()
            );
            if (candidates.isEmpty()) {
                throw new RuntimeException("Không tìm thấy giảng viên nào rảnh và phù hợp điểm uy tín!");
            }
        }

        // 4. Tạo Lời mời & Bắn Noti
        for (InstructorProfile candidate : candidates) {
            try {
                SubstituteInvitation invitation = SubstituteInvitation.builder()
                        .requestId(subRequest.getId())
                        .instructorId(candidate.getId())
                        .status(EInvitationStatus.WAITING)
                        .sentAt(LocalDateTime.now())
                        .build();
                invitationRepository.save(invitation);

                if (candidate.getUser() != null) {
                    notificationService.sendSubstituteInvitation(
                            candidate.getUser(),
                            classTitle,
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
    public void acceptRequest(Long requestId, Long userId) { // 🔥 ĐỔI TÊN THAM SỐ THÀNH userId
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

        // 🔥 LOGIC PHIÊN DỊCH: Tìm Giảng viên từ User ID
        InstructorProfile hero = instructorRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Giảng viên không tồn tại hoặc tài khoản không hợp lệ"));

        Long instructorId = hero.getId(); // Bóc ra ID thực sự (VD: Số 4)

        // 1. Cập nhật Request thành công
        request.setStatus(ESubstituteStatus.MATCHED);
        request.setSubstituteInstructorId(instructorId);
        requestRepository.save(request);

        // 2. Cập nhật trạng thái các lời mời
        List<SubstituteInvitation> allInvitations = invitationRepository.findByRequestId(requestId);

        for (SubstituteInvitation inv : allInvitations) {
            if (inv.getInstructorId().equals(instructorId)) {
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

            schedule.setInstructorId(instructorId);
            schedule.setOperatorStatus("CHANGED_INSTRUCTOR");
            scheduleRepository.save(schedule);
        } else {
            ClassEntity clazz = classRepository.findById(request.getClassId())
                    .orElseThrow(() -> new RuntimeException("Lớp không tồn tại"));

            clazz.setInstructorId(instructorId);
            classRepository.save(clazz);
        }

        // 4. Cộng/Trừ điểm uy tín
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