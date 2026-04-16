package org.example.goalinproject.coaching_group.dto.request;

import lombok.Data;

@Data
public class CancelClassRequest {
    private Boolean confirm; // Cờ xác nhận từ Frontend (người dùng bấm "Đồng ý hủy")
}
