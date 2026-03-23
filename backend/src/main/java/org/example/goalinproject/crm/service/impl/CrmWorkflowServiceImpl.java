package org.example.goalinproject.crm.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.crm.dto.request.CreateWorkflowRequestDto;
import org.example.goalinproject.crm.service.CrmWorkflowService;
import org.example.goalinproject.entity.CrmWorkflow;
import org.example.goalinproject.repository.CrmWorkflowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CrmWorkflowServiceImpl implements CrmWorkflowService {

    private final CrmWorkflowRepository workflowRepository;

    @Override
    @Transactional
    public Map<String, Long> createWorkflow(CreateWorkflowRequestDto request) {

        // Đập phẳng DTO lồng nhau ra để lưu vào Entity
        CrmWorkflow workflow = CrmWorkflow.builder()
                .ruleName(request.getRuleName())
                .triggerType(request.getTrigger().getType())
                .triggerCondition(request.getTrigger().getCondition())
                .actionType(request.getAction().getType())
                .actionTemplateId(request.getAction().getTemplateId())
                .delayMinutes(request.getAction().getDelayMinutes())
                .isActive(true)
                .build();

        workflow = workflowRepository.save(workflow);

        // Trả về đúng format như tài liệu: data.workflow_id
        Map<String, Long> response = new HashMap<>();
        response.put("workflow_id", workflow.getId());

        return response;
    }
}