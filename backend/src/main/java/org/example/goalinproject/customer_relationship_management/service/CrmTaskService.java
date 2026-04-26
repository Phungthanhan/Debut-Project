package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.TaskListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CrmTaskService {
    Page<TaskListResponse> searchMyTasks(Long assigneeId, TaskSearchRequest request, Pageable pageable);
    long countOverdueTasks(Long assigneeId);
    Long createTask(TaskCreateRequest request, Long assigneeId);
    void updateTask(Long id, TaskUpdateRequest request);
    void markTaskAsCompleted(Long id);
    void updateTaskStatus(Long taskId, String newStatus, Long userId);
}
