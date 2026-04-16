package org.example.goalinproject.common.notification.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.notification.dto.request.BatchMarkReadRequest;
import org.example.goalinproject.common.notification.dto.response.NotificationListResponse;
import org.example.goalinproject.common.notification.dto.response.NotificationResponse;
import org.example.goalinproject.common.notification.service.NotificationService;
import org.example.goalinproject.entity.Notification;
import org.example.goalinproject.repository.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    // --- API-053: Get List ---
    @Override
    public NotificationListResponse getUserNotifications(Long userId, int page, int limit, Boolean isRead) {
        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        Page<Notification> pageResult;

        // Chỉ lấy những tin chưa bị xóa mềm (deletedAt is null)
        if (isRead != null) {
            pageResult = notificationRepository.findByUserIdAndIsReadAndDeletedAtIsNull(userId, isRead, pageable);
        } else {
            pageResult = notificationRepository.findByUserIdAndDeletedAtIsNull(userId, pageable);
        }

        long unreadCount = notificationRepository.countByUserIdAndIsReadFalseAndDeletedAtIsNull(userId);

        List<NotificationResponse> items = pageResult.getContent().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return NotificationListResponse.builder()
                .totalItems(pageResult.getTotalElements())
                .unreadCount(unreadCount)
                .items(items)
                .build();
    }

    // --- API-054: Mark as Read ---
    @Override
    @Transactional
    public NotificationResponse markAsRead(Long userId, Long notificationId) {
        // Kiểm tra tồn tại và chưa bị xóa
        Notification notification = notificationRepository.findByIdAndUserId(notificationId, userId);

        if (notification == null || notification.getDeletedAt() != null) {
            throw new RuntimeException("Notification not found");
        }

        if (!notification.isRead()) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }

        return mapToDTO(notification);
    }

    // --- API-055: Batch Mark Read ---
    @Override
    @Transactional
    public int batchMarkRead(Long userId, BatchMarkReadRequest request) {
        LocalDateTime now = LocalDateTime.now();

        if (request.isMarkAll()) {
            return notificationRepository.markAllAsRead(userId, now);
        }

        if (request.getNotificationIds() != null && !request.getNotificationIds().isEmpty()) {
            if (request.getNotificationIds().size() > 100) {
                throw new RuntimeException("Too many IDs in one request (Limit 100)");
            }
            return notificationRepository.markListAsRead(userId, request.getNotificationIds(), now);
        }

        throw new RuntimeException("Invalid Request: Provide notification_ids or mark_all=true");
    }

    // --- API-056: Soft Delete ---
    @Override
    @Transactional
    public void deleteNotification(Long userId, Long notificationId) {
        Notification notification = notificationRepository.findByIdAndUserIdAndDeletedAtIsNull(notificationId, userId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        notification.setDeletedAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }

    // --- Private Helper (Chỉ dùng trong class này) ---
    private NotificationResponse mapToDTO(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .title(n.getTitle())
                .content(n.getContent())
                .isRead(n.isRead())
                .createdAt(n.getCreatedAt())
                // Fallback type về SYSTEM nếu null
                .type(n.getType() != null ? n.getType() : "SYSTEM")
                // Map actionTarget -> targetUrl
                .targetUrl(n.getActionTarget())
                .build();
    }
}