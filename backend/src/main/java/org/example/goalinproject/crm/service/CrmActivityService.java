package org.example.goalinproject.crm.service;

import org.example.goalinproject.crm.dto.request.LogActivityRequestDto;

import java.util.Map;

public interface CrmActivityService {
    // Trả về Map chứa timeline_id và new_score như trong tài liệu
    Map<String, Object> logActivity(Long leadId, LogActivityRequestDto request, Long saleId);
}