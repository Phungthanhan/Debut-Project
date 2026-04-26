package org.example.goalinproject.customer_relationship_management.service.utils;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class WorkflowTimeUtil {

    private static final LocalTime START_WORK_TIME = LocalTime.of(8, 0);
    private static final LocalTime END_WORK_TIME = LocalTime.of(17, 0);

    public static LocalDateTime adjustToSafeTimeWindow(LocalDateTime scheduledTime) {
        // 🌟 FIX BUG 3.1: Kiểm tra xem có rơi vào ngày nghỉ không, nếu có đẩy sang Thứ 2
        if (scheduledTime.getDayOfWeek() == java.time.DayOfWeek.SATURDAY) {
            scheduledTime = scheduledTime.plusDays(2).with(START_WORK_TIME);
        } else if (scheduledTime.getDayOfWeek() == java.time.DayOfWeek.SUNDAY) {
            scheduledTime = scheduledTime.plusDays(1).with(START_WORK_TIME);
        }

        LocalTime timeOfSchedule = scheduledTime.toLocalTime();

        if (timeOfSchedule.isBefore(START_WORK_TIME)) {
            return scheduledTime.with(START_WORK_TIME);
        }

        if (!timeOfSchedule.isBefore(END_WORK_TIME)) {
            LocalDateTime nextDay = scheduledTime.plusDays(1).with(START_WORK_TIME);
            return adjustToSafeTimeWindow(nextDay); // Đệ quy để lặp lại check lỡ ngày mai là T7/CN
        }

        return scheduledTime;
    }
}