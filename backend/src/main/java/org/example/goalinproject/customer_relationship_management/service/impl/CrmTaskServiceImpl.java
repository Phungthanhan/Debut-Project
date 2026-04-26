package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.enums.TaskStatus;
import org.example.goalinproject.entity.CrmTask;
import org.example.goalinproject.repository.CrmTaskRepository;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.TaskListResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmTaskService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CrmTaskServiceImpl implements CrmTaskService {

    private final CrmTaskRepository crmTaskRepository;
    // Inject thêm CrmLeadRepository nếu muốn query lấy Tên Lead đắp vào response

    @Override
    @Transactional(readOnly = true)
    public Page<TaskListResponse> searchMyTasks(Long assigneeId, TaskSearchRequest request, Pageable pageable) {
        Page<CrmTask> tasks = crmTaskRepository.searchTasks(
                assigneeId,
                request.getStatus(),
                request.getFromDate(),
                request.getToDate(),
                pageable
        );

        return tasks.map(task -> TaskListResponse.builder()
                .id(task.getId())
                .leadId(task.getLeadId())
                .taskType(task.getTaskType())
                .subject(task.getSubject())
                .description(task.getDescription())
                .dueDate(task.getDueDate())
                .status(task.getStatus())
                .createdAt(task.getCreatedAt())
                // .leadName(...) -> Viết query lấy tên nhét vào đây nếu cần
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public long countOverdueTasks(Long assigneeId) {
        // Loại trừ các Task đã XONG hoặc BỊ HỦY, chỉ đếm TODO hoặc IN_PROGRESS bị trễ hạn
        List<TaskStatus> excludedStatuses = List.of(TaskStatus.COMPLETED, TaskStatus.CANCELLED);
        return crmTaskRepository.countOverdueTasks(assigneeId, excludedStatuses, LocalDateTime.now());
    }

    @Override
    @Transactional
    public Long createTask(TaskCreateRequest request, Long assigneeId) {
        if (request.getDueDate() != null && request.getDueDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Không thể đặt lịch hẹn ở trong quá khứ. Vui lòng chọn thời gian tương lai.");
        }
        CrmTask task = CrmTask.builder()
                .leadId(request.getLeadId())
                .assigneeId(assigneeId)
                .taskType(request.getTaskType())
                .subject(request.getSubject())
                .description(request.getDescription())
                .dueDate(request.getDueDate())
                .status(TaskStatus.TODO) // Mặc định khi tạo mới
                .build();
        return crmTaskRepository.save(task).getId();
    }

    @Override
    @Transactional
    public void updateTask(Long id, TaskUpdateRequest request) {
        if (request.getDueDate() != null && request.getDueDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Không thể đặt lịch hẹn ở trong quá khứ. Vui lòng chọn thời gian tương lai.");
        }
        CrmTask task = crmTaskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhiệm vụ"));

        task.setTaskType(request.getTaskType());
        task.setSubject(request.getSubject());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());

        crmTaskRepository.save(task);
    }

    @Override
    @Transactional
    public void markTaskAsCompleted(Long id) {
        CrmTask task = crmTaskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhiệm vụ"));

        task.setStatus(TaskStatus.COMPLETED);
        crmTaskRepository.save(task);
    }
    @Override
    @Transactional
    public void updateTaskStatus(Long taskId, String newStatus, Long userId) {
        CrmTask task = crmTaskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy công việc"));

        // 🌟 FIX LỖI 1: Dùng getAssigneeId() thay vì getCreatedBy() để khớp với Entity của bạn
        if (!task.getAssigneeId().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền sửa công việc này");
        }

        // 🌟 FIX LỖI 2: Chuyển đổi String (newStatus) thành Enum (TaskStatus)
        org.example.goalinproject.customer_relationship_management.enums.TaskStatus statusEnum;
        try {
            statusEnum = org.example.goalinproject.customer_relationship_management.enums.TaskStatus.valueOf(newStatus);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Trạng thái công việc không hợp lệ: " + newStatus);
        }

        task.setStatus(statusEnum);
        task.setUpdatedAt(LocalDateTime.now());
        crmTaskRepository.save(task);
    }
}
