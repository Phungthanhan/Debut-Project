package org.example.goalinproject.workshop_management.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.example.goalinproject.entity.WorkshopRules;
import org.springframework.stereotype.Component;

@Component
@Converter(autoApply = false)
public class WorkshopRulesConverter implements AttributeConverter<WorkshopRules, String> {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(WorkshopRules attribute) {
        if (attribute == null) return null;
        try {
            return objectMapper.writeValueAsString(attribute);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Lỗi convert WorkshopRules sang JSON", e);
        }
    }

    @Override
    public WorkshopRules convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) return new WorkshopRules();
        try {
            return objectMapper.readValue(dbData, WorkshopRules.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Lỗi convert JSON sang WorkshopRules", e);
        }
    }
}
