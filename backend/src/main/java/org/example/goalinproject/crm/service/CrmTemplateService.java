package org.example.goalinproject.crm.service;
import org.example.goalinproject.crm.dto.request.CreateTemplateRequestDto;
import org.example.goalinproject.entity.CrmTemplate;

import java.util.List;
import java.util.Map;

public interface CrmTemplateService {
    Map<String, Long> createTemplate(CreateTemplateRequestDto request);
    List<CrmTemplate> getAllTemplates();
}