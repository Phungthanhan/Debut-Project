package org.example.goalinproject.common.notification.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.common.notification.service.NotificationDispatchService;
import org.example.goalinproject.entity.NotificationQueue;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.NotificationConfigRepository;
import org.example.goalinproject.repository.NotificationQueueRepository;
import org.example.goalinproject.repository.UserRepository;
// Bỏ import PageRequest vì Native Query đã có LIMIT
// import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationDispatchServiceImpl implements NotificationDispatchService {

    private final NotificationQueueRepository queueRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final ObjectMapper objectMapper;
    private final NotificationConfigRepository configRepository;
    private final NotificationAsyncWorker asyncWorker;

    @Override
    @Transactional
    public Map<String, Object> dispatch(int batchSize) {
        // --- 0. CƠ CHẾ TỰ KHẮC PHỤC (SELF-HEALING) ---
        // Nếu có tin nào đang PROCESSING quá 10 phút mà chưa xong -> Reset về PENDING
        LocalDateTime stuckTime = LocalDateTime.now().minusMinutes(10);
        int resetCount = queueRepository.resetStuckProcessing(stuckTime);
        if (resetCount > 0) {
            log.warn("Đã khôi phục {} tin bị treo trạng thái PROCESSING về PENDING", resetCount);
        }

        // --- 1. DỌN DẸP DỮ LIỆU CŨ ---
        // Chỉ nên chạy cái này mỗi ngày 1 lần hoặc cấu hình riêng, nhưng để đây tạm cũng được
        // Để tối ưu, ta có thể check nếu là giờ chẵn mới chạy dòng này
        if (LocalDateTime.now().getMinute() == 0) {
            int retentionDays = getConfigIntValue("NOTIFICATION_CLEANUP_DAYS", 7);
            LocalDateTime cutoffTime = LocalDateTime.now().minusDays(retentionDays);
            queueRepository.deleteOldRecords(cutoffTime);
        }

        // --- 2. LẤY DANH SÁCH CẦN GỬI (SỬ DỤNG KỸ THUẬT SKIP LOCKED) ---
        // SỬA LỖI Ở ĐÂY: Dùng hàm mới, bỏ PageRequest vì Native Query đã có LIMIT :limit
        List<NotificationQueue> items = queueRepository.findPendingNotificationsWithLock(batchSize);

        if (!items.isEmpty()) {
            log.info("Đã tìm thấy {} email cần gửi. Đang đẩy sang Worker...", items.size());
        }

        // --- 3. PHÂN PHỐI VIỆC CHO WORKER ---
        for (NotificationQueue item : items) {
            // Quan trọng: Đánh dấu PROCESSING ngay trong transaction này
            // Để đảm bảo dù Worker chạy chậm thì DB cũng biết tin này đang được xử lý
            item.setStatus("PROCESSING");
            item.setUpdatedAt(LocalDateTime.now()); // Cập nhật thời gian để tránh bị quét lại
            queueRepository.save(item);

            // Đẩy việc sang luồng riêng (Async)
            asyncWorker.processNotificationItem(item);

        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("dispatched", items.size());
        summary.put("message", "Tasks submitted to background workers");
        return summary;
    }

    // ... (Các hàm private giữ nguyên không đổi) ...

    private int getConfigIntValue(String key, int defaultValue) {
        return configRepository.findByConfigKey(key)
                .map(c -> {
                    try {
                        return Integer.parseInt(c.getConfigValue());
                    } catch (NumberFormatException e) {
                        return defaultValue;
                    }
                })
                .orElse(defaultValue);
    }
}