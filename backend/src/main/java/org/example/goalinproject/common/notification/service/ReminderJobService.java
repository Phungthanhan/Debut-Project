package org.example.goalinproject.common.notification.service;

import java.util.List;
import java.util.Map;

public interface ReminderJobService {
    /**
     * Quét và sinh nhắc nhở tự động
     * @param scanTypes Danh sách loại quét (VD: ["CLASS"])
     * @param lookaheadMinutes Quét trước bao nhiêu phút (VD: 1440 = 24h)
     * @return Map kết quả tóm tắt (số lượng sinh ra)
     */
    Map<String, Object> generateReminders(List<String> scanTypes, int lookaheadMinutes);

    // --- JOB 2: DISPATCH (Gửi Email) ---
    Map<String, Object> dispatchReminders();
}