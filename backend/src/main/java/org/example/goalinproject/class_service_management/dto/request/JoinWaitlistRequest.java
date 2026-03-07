package org.example.goalinproject.class_service_management.dto.request;

import lombok.Data;

@Data
public class JoinWaitlistRequest {
    private Long studentId; // ID của học viên muốn tham gia hàng đợi
}