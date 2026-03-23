package org.example.goalinproject.class_preparation.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_preparation.service.ClassPreparationService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/schedules") // Đường dẫn gốc khớp với axios của frontend
@RequiredArgsConstructor
public class ClassScheduleController {

    private final ClassPreparationService classPreparationService;

    // API 5.7: Đánh dấu kết thúc/hoàn thành buổi học
    @PutMapping("/{id}/complete")
    public ApiResponse<Boolean> completeSchedule(@PathVariable("id") Long scheduleId, @CurrentUser User user) {

        Boolean result = classPreparationService.completeSchedule(scheduleId, user.getId());

        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Đã kết thúc buổi học thành công")
                .result(result)
                .build();
    }
}
