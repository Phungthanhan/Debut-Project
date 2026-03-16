package org.example.goalinproject.crm.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.crm.dto.request.LogActivityRequestDto;
import org.example.goalinproject.crm.service.CrmActivityService;
import org.example.goalinproject.entity.User;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crm/leads")
@RequiredArgsConstructor
public class CrmActivityController {

    private final CrmActivityService activityService;

    // API-CRM-105: Sale ghi nhận tương tác (Log Call)
    @PostMapping("/{id}/activities")
    public ApiResponse<?> logActivity(
            @PathVariable("id") Long leadId,
            @Valid @RequestBody LogActivityRequestDto request,
            @CurrentUser User currentUser
    ) {
        Long saleId = currentUser.getId();

        return ApiResponse.success(
                activityService.logActivity(leadId, request, saleId),
                "Lưu lịch sử tương tác thành công"
        );
    }
}