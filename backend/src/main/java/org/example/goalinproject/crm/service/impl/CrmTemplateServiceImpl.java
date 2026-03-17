package org.example.goalinproject.crm.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.crm.dto.request.CreateTemplateRequestDto;
import org.example.goalinproject.crm.service.CrmTemplateService;
import org.example.goalinproject.entity.CrmTemplate;
import org.example.goalinproject.repository.CrmTemplateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CrmTemplateServiceImpl implements CrmTemplateService {

    private final CrmTemplateRepository templateRepository;
    private final ObjectMapper objectMapper; // Thư viện của Spring Boot giúp chuyển List -> JSON String

    @Override
    @Transactional
    public Map<String, Long> createTemplate(CreateTemplateRequestDto request) {

        // 1. Chuyển mảng variables (List<String>) thành chuỗi JSON (String)
        String variablesJsonString = "[]";
        try {
            if (request.getVariables() != null && !request.getVariables().isEmpty()) {
                variablesJsonString = objectMapper.writeValueAsString(request.getVariables());
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Lỗi định dạng biến (Variables) thành JSON", e);
        }

        // 2. Build đối tượng Entity
        CrmTemplate template = CrmTemplate.builder()
                .name(request.getName())
                .type(request.getType())
                .content(request.getContent())
                .variablesJson(variablesJsonString) // Gắn chuỗi JSON vào đây
                .build();

        // 3. Lưu vào Database
        template = templateRepository.save(template);

        // 4. Trả về đúng format như tài liệu: data.template_id
        Map<String, Long> response = new HashMap<>();
        response.put("template_id", template.getId());

        return response;
    }


    // Trong CrmTemplateServiceImpl.java
    @Override
    public List<CrmTemplate> getAllTemplates() {
        return templateRepository.findAll();
    }
}