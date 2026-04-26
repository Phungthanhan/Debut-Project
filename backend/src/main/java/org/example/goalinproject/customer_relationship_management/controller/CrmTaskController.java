package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.TaskListResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmTaskService;
import org.example.goalinproject.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crm/tasks")
@RequiredArgsConstructor
public class CrmTaskController {

    private final CrmTaskService taskService;

    // 1. Lấy danh sách việc cần làm
    @GetMapping
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TASK_VIEW + "')")
    public ApiResponse<Page<TaskListResponse>> getMyTasks(
            @ModelAttribute TaskSearchRequest request,
            Pageable pageable,
            @CurrentUser User user) { // 🌟 Lấy User từ Token
        return ApiResponse.success(taskService.searchMyTasks(user.getId(), request, pageable));
    }

    // 2. Đếm số việc trễ hạn
    @GetMapping("/count-overdue")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TASK_VIEW + "')")
    public ApiResponse<Long> countOverdueTasks(@CurrentUser User user) {
        return ApiResponse.success(taskService.countOverdueTasks(user.getId()));
    }

    // 3. Tạo nhắc hẹn mới cho Lead
    @PostMapping
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TASK_MANAGE + "')")
    public ApiResponse<Long> createTask(@RequestBody TaskCreateRequest request, @CurrentUser User user) {
        return ApiResponse.created(taskService.createTask(request, user.getId()));
    }

    // 4. Sửa nội dung nhắc hẹn
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TASK_MANAGE + "')")
    public ApiResponse<Void> updateTask(@PathVariable Long id, @RequestBody TaskUpdateRequest request) {
        taskService.updateTask(id, request);
        return ApiResponse.success("Cập nhật task thành công");
    }

    // 5. Đánh dấu đã xong việc (Tick xanh)
    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TASK_MANAGE + "')")
    public ApiResponse<Void> markTaskAsCompleted(@PathVariable Long id) {
        taskService.markTaskAsCompleted(id);
        return ApiResponse.success("Đã hoàn thành task");
    }
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TASK_MANAGE + "')")
    public ApiResponse<Void> toggleTaskStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @CurrentUser User user // Dùng @CurrentUser thay cho hardcode
    ) {
        taskService.updateTaskStatus(id, status, user.getId());
        return ApiResponse.success("Đổi trạng thái task thành công");
    }
}