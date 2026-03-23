package org.example.goalinproject.common.notification.service;

import java.util.Map;

public interface NotificationDispatchService {

    /**
     * Hàm xử lý hàng đợi thông báo (Worker Job)
     * CronJob sẽ gọi hàm này định kỳ.
     *
     * @param batchSize: Số lượng tin xử lý mỗi lần quét
     * @return Map thống kê kết quả (processed, success, failed)
     */
    Map<String, Object> dispatch(int batchSize);
}