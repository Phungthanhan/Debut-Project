package org.example.goalinproject.class_preparation.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_preparation.dto.response.TeachingSlotResponse;
import org.example.goalinproject.class_preparation.service.ClassPreparationService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/instructors/me")
@RequiredArgsConstructor
public class InstructorScheduleController {

    private final ClassPreparationService classPreparationService;

    @GetMapping("/schedule")
    public ApiResponse<List<TeachingSlotResponse>> getMySchedule(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @CurrentUser User currentUser) {

        // Logic mặc định: Nếu không truyền gì cả -> Lấy lịch HÔM NAY
        if (from == null) from = LocalDate.now();
        if (to == null) to = from; // Nếu chỉ truyền from -> Lấy 1 ngày từ from

        // Gọi Service với khoảng thời gian
        return ApiResponse.<List<TeachingSlotResponse>>builder()
                .result(classPreparationService.getInstructorSchedule(currentUser.getId(), from, to))
                .build();
    }
}
