package org.example.goalinproject.customer_relationship_management.service.utils;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class WorkflowTimeUtil {

    // Khung giờ hành chính: 08:00 đến 17:00
    private static final LocalTime START_WORK_TIME = LocalTime.of(8, 0);
    private static final LocalTime END_WORK_TIME = LocalTime.of(17, 0);

    /**
     * Thuật toán điều chỉnh thời gian dự kiến chạy vào khung giờ an toàn.
     * @param scheduledTime Thời gian dự kiến ban đầu (VD: now + 5 hours)
     * @return Thời gian đã được làm tròn vào giờ hành chính
     */
    public static LocalDateTime adjustToSafeTimeWindow(LocalDateTime scheduledTime) {
        LocalTime timeOfSchedule = scheduledTime.toLocalTime();

        // Trạng thái 1: Rơi vào rạng sáng (Trước 8h00) -> Ép lên 8h00 SÁNG CÙNG NGÀY
        // Ví dụ: Dự kiến chạy lúc 03:00 -> Sửa thành 08:00 hôm nay
        if (timeOfSchedule.isBefore(START_WORK_TIME)) {
            return scheduledTime.with(START_WORK_TIME);
        }

        // Trạng thái 2: Rơi vào chiều tối muộn (Sau 17h00) -> Ép sang 8h00 SÁNG HÔM SAU
        // Ví dụ: Dự kiến chạy lúc 22:00 -> Sửa thành 08:00 ngày mai
        if (!timeOfSchedule.isBefore(END_WORK_TIME)) {
            return scheduledTime.plusDays(1).with(START_WORK_TIME);
        }

        // Trạng thái 3: Nằm ngoan ngoãn trong khoảng 08:00 - 17:00 -> Giữ nguyên
        return scheduledTime;
    }
}