package org.example.goalinproject.class_service_management.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class HandlePendingClassRequest {
    // Hành động: "FORCE_OPEN", "EXTEND", "CANCEL"
    private String action;

    // Chỉ dùng khi chọn EXTEND (Gia hạn)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime newDeadline;

    // Chỉ dùng khi chọn CANCEL (Lý do hủy)
    private String cancelReason;
}