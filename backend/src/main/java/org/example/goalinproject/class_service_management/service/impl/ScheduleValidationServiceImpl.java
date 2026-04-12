package org.example.goalinproject.class_service_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.service.ScheduleValidationService;
import org.example.goalinproject.repository.ClassScheduleRepository;
import org.example.goalinproject.repository.CoachingSlotRepository;
// Import thêm các Repository của Public Class, Workshop, Group Coaching ở đây...
// import org.example.goalinproject.repository.PublicClassSlotRepository;
// import org.example.goalinproject.repository.WorkshopRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor

public class ScheduleValidationServiceImpl implements ScheduleValidationService {
    private final CoachingSlotRepository coachingSlotRepo;
    private final ClassScheduleRepository classScheduleRepo;

    public void validateUserAvailability(Long userId, LocalDateTime newStart, LocalDateTime newEnd, String roleName, Long excludeSessionId,Long excludeClassId) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
        String timeStr = newStart.format(formatter) + " - " + newEnd.format(formatter);

        // 1. Kiểm tra kẹt lịch trong mảng Coaching 1:1
        boolean isBusyInCoaching = coachingSlotRepo.isUserBusyInCoaching(userId, newStart, newEnd, excludeSessionId);
        if (isBusyInCoaching) {
            throw new RuntimeException(roleName + " đã có lịch dạy/học Coaching 1:1 vào lúc " + timeStr + ". Vui lòng chọn giờ khác!");
        }

        boolean isBusyInClass = classScheduleRepo.isUserBusyInClass(userId, newStart, newEnd, excludeClassId);
        if (isBusyInClass) {
            throw new RuntimeException(roleName + " đang kẹt lịch dạy/trực tại một Lớp học hoặc Workshop khác vào lúc " + timeStr);
        }
        /*
        // 2. Kiểm tra kẹt lịch trong mảng Lớp Public
        boolean isBusyInPublicClass = publicClassSlotRepo.isUserBusyInPublicClass(userId, newStart, newEnd, excludePublicClassId);
        if (isBusyInPublicClass) {
            throw new RuntimeException(roleName + " đang có lịch tại Lớp Public vào lúc " + timeStr + ". Vui lòng chọn giờ khác!");
        }
        */

        /*
        // 3. Kiểm tra kẹt lịch trong mảng Workshop
        boolean isBusyInWorkshop = workshopRepo.isUserBusyInWorkshop(userId, newStart, newEnd, excludeWorkshopId);
        if (isBusyInWorkshop) {
            throw new RuntimeException(roleName + " đang tham gia Workshop vào lúc " + timeStr + ". Vui lòng chọn giờ khác!");
        }
        */

        /*
        // 4. Kiểm tra kẹt lịch trong mảng Coaching Group (Nhóm)
        boolean isBusyInCoachingGroup = coachingGroupSlotRepo.isUserBusyInCoachingGroup(userId, newStart, newEnd, excludeGroupId);
        if (isBusyInCoachingGroup) {
            throw new RuntimeException(roleName + " đang có lịch tại lớp Coaching Nhóm vào lúc " + timeStr + ". Vui lòng chọn giờ khác!");
        }
        */
    }
}
