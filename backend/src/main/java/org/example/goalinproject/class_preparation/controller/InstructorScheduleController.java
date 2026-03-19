package org.example.goalinproject.class_preparation.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.class_preparation.dto.response.TeachingSlotResponse;
import org.example.goalinproject.class_preparation.service.ClassPreparationService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.InstructorProfileRepository;
import org.example.goalinproject.teaching_management.service.InstructorService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/instructors/me")
@RequiredArgsConstructor
public class InstructorScheduleController {

    private final ClassPreparationService classPreparationService;
    private final InstructorProfileRepository instructorProfileRepository;

    @GetMapping("/schedule")
    public ApiResponse<List<TeachingSlotResponse>> getMySchedule(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @CurrentUser User currentUser) {

        // Logic mặc định: Nếu không truyền gì cả -> Lấy lịch HÔM NAY
        if (from == null) from = LocalDate.now();
        if (to == null) to = from; // Nếu chỉ truyền from -> Lấy 1 ngày từ from

        // 2. Gọi Service với khoảng thời gian
        return ApiResponse.<List<TeachingSlotResponse>>builder()
                .result(classPreparationService.getInstructorSchedule(currentUser.getId(), from, to))
                .build();
    }

    // API 5.7: Kết thúc buổi học
    @PutMapping("/schedules/{scheduleId}/complete")
    // @PreAuthorize("hasAuthority('...')")
    public ApiResponse<Void> completeClassSchedule(
            @PathVariable Long scheduleId,
            @CurrentUser User currentUser) {

        classPreparationService.completeClassSchedule(scheduleId, currentUser.getId());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Buổi học đã kết thúc thành công")
                .build();
    }
}
