package org.example.goalinproject.class_service_management.service;

import org.example.goalinproject.entity.SubstituteRequest;
import org.example.goalinproject.class_service_management.dto.request.CreateSubstituteRequest;

public interface SubstituteService {
    // 1. Admin tạo yêu cầu & Hệ thống tự bắn lời mời
    SubstituteRequest createAndBroadcastRequest(CreateSubstituteRequest request);
    // 2. Giảng viên bấm "Chấp nhận" (Ai nhanh thì được)
    void acceptRequest(Long requestId, Long instructorId);
    // Kco ng thay hủy lớp
    void stopSubstituteSearch(Long classId);
}