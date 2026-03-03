package org.example.goalinproject.class_service_management.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class InviteWaitlistRequest {
    private List<Long> waitlistIds; // Danh sách ID các dòng waitlist đang được bôi đen
    private Long invitedClassId;    // Lớp thực tế mà nhân viên muốn bẻ lái mời vào
}