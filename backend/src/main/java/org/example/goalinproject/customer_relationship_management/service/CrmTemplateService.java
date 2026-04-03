package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.request.CrmTemplateRequest;
import org.example.goalinproject.customer_relationship_management.dto.request.TestSendRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.CrmTemplateResponse;

import java.util.List;

public interface CrmTemplateService {
    List<CrmTemplateResponse> getTemplates(String channel);
    CrmTemplateResponse createTemplate(CrmTemplateRequest request);
    CrmTemplateResponse updateTemplate(Long id, CrmTemplateRequest request);
    void deleteTemplate(Long id);

    // API Đặc thù
    String syncZaloTemplates();
    void testSendTemplate(Long id, TestSendRequest request);
    String syncBrevoTemplates();
}
