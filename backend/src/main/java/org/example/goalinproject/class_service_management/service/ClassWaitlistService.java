package org.example.goalinproject.class_service_management.service;

import org.example.goalinproject.class_service_management.dto.request.InviteWaitlistRequest;
import org.example.goalinproject.class_service_management.dto.response.WaitlistResponseDTO;

import java.util.List;

public interface ClassWaitlistService {
    void joinWaitlist(Long classId, Long studentId);
    List<WaitlistResponseDTO> getWaitlistByClass(Long classId);
    void inviteStudents(InviteWaitlistRequest request);
    // Thêm hàm này để xử lý khi thanh toán thành công
    void confirmWaitlistPayment(Long waitlistId);

}
