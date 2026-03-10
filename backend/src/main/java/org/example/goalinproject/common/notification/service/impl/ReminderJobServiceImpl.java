package org.example.goalinproject.common.notification.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.service.ReminderJobService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Slf4j
@Service
public class ReminderJobServiceImpl implements ReminderJobService {

    private final ClassScheduleRepository classScheduleRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationQueueRepository notificationQueueRepository;
    private final NotificationDispatchServiceImpl notificationDispatchService;
    private final NotificationConfigRepository notificationConfigRepository;
    private final ObjectMapper objectMapper;

    // ... (Giữ nguyên hàm generateReminders như cũ) ...
    @Override
    @Transactional
    public Map<String, Object> generateReminders(List<String> scanTypes, int lookaheadMinutes) {
        // Code logic tạo nhắc nhở giữ nguyên...
        // (Tôi rút gọn đoạn này để tập trung vào phần Scheduled ở dưới)
        return Map.of("status", "kept_original_logic");
    }

    @Override
    public Map<String, Object> dispatchReminders() {
        // Lấy 20 email mỗi lần quét.
        // Với tốc độ quét 10s/lần -> Gửi được 120 email/phút -> 7200 email/giờ.
        // Đây là con số an toàn cho Brevo và Server của bạn.
        return notificationDispatchService.dispatch(20);
    }

    // --- CẤU HÌNH TỐI ƯU ---

    /**
     * 1. JOB TẠO NHẮC NHỞ (Generate)
     * - Tần suất: 15 phút (900000 ms)
     * - Lý do: Lịch học không thay đổi quá nhanh. Quét 15 phút/lần là đủ để bắt các lớp sắp diễn ra
     * trong vòng 30-60 phút tới (tuỳ config CLASS_SCAN_WINDOW_MINUTES).
     * - Dùng fixedDelay để đảm bảo lần quét trước xong hẳn mới đếm giờ tiếp.
     */
    @Scheduled(fixedDelay = 900000)
    @Transactional
    public void autoGenerateReminders() {
        int scanMinutes = notificationConfigRepository.findByConfigKey("CLASS_SCAN_WINDOW_MINUTES")
                .map(c -> Integer.parseInt(c.getConfigValue()))
                .orElse(60); // Mặc định quét trước 60 phút
        this.generateReminders(List.of("CLASS"), scanMinutes);
    }

    /**
     * 2. JOB GỬI MAIL (Dispatch) - Worker chính
     * - Tần suất: 10 giây (10000 ms)
     * - Lý do:
     * + 1 phút (60000) là quá lâu nếu User đang chờ mã OTP hoặc xác nhận.
     * + 1 giây (1000) là quá nhanh, làm log console chạy loạn xạ và tốn CPU.
     * + 10 giây là "Điểm vàng": Hệ thống phản hồi đủ nhanh mà Server vẫn thảnh thơi.
     * + Kỹ thuật SKIP LOCKED trong Repository đã giúp query này cực nhẹ, nên chạy 10s/lần là rất an toàn.
     */
    @Scheduled(fixedDelay = 10000)
    public void autoDispatchReminders() {
        this.dispatchReminders();
    }
}