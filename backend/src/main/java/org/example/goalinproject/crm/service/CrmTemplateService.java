package org.example.goalinproject.crm.service;

import org.example.goalinproject.crm.dto.request.CreateTemplateRequestDto;
import org.example.goalinproject.entity.CrmTemplate;
import java.util.List;
import java.util.Map;

public interface CrmTemplateService {

    // 🌟 HÀM MỚI: Gọi API đồng bộ danh sách template từ Brevo
    void syncTemplatesFromBrevo();

    Map<String, Long> createTemplate(CreateTemplateRequestDto request);

    // Hàm cũ: Lấy toàn bộ danh sách hiển thị ra Dropdown cho FE
    List<CrmTemplate> getAllTemplates();
}