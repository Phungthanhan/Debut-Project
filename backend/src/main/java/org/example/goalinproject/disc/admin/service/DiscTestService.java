package org.example.goalinproject.disc.admin.service;

import org.example.goalinproject.disc.admin.dto.request.CreateDiscTestRequest;
import org.example.goalinproject.disc.admin.dto.request.UpdateDiscTestRequest;
import org.example.goalinproject.entity.DiscTest;

import java.util.Map;

public interface DiscTestService {
    DiscTest createTemplate(CreateDiscTestRequest request);

    DiscTest updateTemplate(Long templateId, UpdateDiscTestRequest request);

    Map<String, Object> cloneTemplate(Long templateId);
}
