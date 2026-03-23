package org.example.goalinproject.crm.service;

import org.example.goalinproject.crm.dto.request.CreateWorkflowRequestDto;

import java.util.Map;

public interface CrmWorkflowService {
    Map<String, Long> createWorkflow(CreateWorkflowRequestDto request);
}
