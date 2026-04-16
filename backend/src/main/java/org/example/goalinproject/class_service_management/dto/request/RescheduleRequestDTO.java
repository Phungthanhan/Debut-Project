package org.example.goalinproject.class_service_management.dto.request;

import lombok.Data;

@Data
public class RescheduleRequestDTO {
    private Long participationId; // ID phiếu đăng ký hiện tại
    private Long newClassId;      // ID lớp học mới muốn chuyển sang

    // 🔥 Cờ quan trọng nhất của Phần A
    // Mặc định là false (Học viên tự làm). Nếu Admin gọi API thì FE sẽ truyền true
    private boolean isSystemAction;
}