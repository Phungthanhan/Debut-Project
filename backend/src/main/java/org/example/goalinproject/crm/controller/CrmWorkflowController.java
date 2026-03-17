package org.example.goalinproject.crm.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.crm.dto.request.CreateWorkflowRequestDto;
import org.example.goalinproject.crm.service.CrmWorkflowService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crm/workflows")
@RequiredArgsConstructor
public class CrmWorkflowController {

    private final CrmWorkflowService workflowService;

    // API-CRM-006: Đăng ký Kịch bản Tự động
    @PostMapping
    public ApiResponse<?> createWorkflow(@Valid @RequestBody CreateWorkflowRequestDto request) {
        return ApiResponse.success(
                workflowService.createWorkflow(request),
                "Kịch bản tự động hóa đã được kích hoạt thành công"
        );
    }
}