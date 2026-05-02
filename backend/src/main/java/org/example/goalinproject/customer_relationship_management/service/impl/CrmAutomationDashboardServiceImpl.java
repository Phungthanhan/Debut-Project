package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.service.CrmAutomationDashboardService;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.entity.CrmMarketingInteraction;
import org.example.goalinproject.repository.CrmAutomationEnrollmentRepository;
import org.example.goalinproject.repository.CrmBlacklistRepository;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.example.goalinproject.repository.CrmMarketingInteractionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CrmAutomationDashboardServiceImpl implements CrmAutomationDashboardService {

    private final CrmAutomationEnrollmentRepository enrollmentRepository;
    private final CrmMarketingInteractionRepository interactionRepository;
    private final CrmBlacklistRepository blacklistRepository;

    // 🌟 1. Nhúng thêm CrmLeadRepository vào đây
    private final CrmLeadRepository leadRepository;

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getGlobalMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("activeLeadsInWorkflow", enrollmentRepository.countActiveEnrollments());
        metrics.put("messagesSentToday", interactionRepository.countMessagesSentToday());
        metrics.put("totalBlacklisted", blacklistRepository.count());
        return metrics;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getRecentActivities() {
        // 1. Lấy 50 hoạt động mới nhất
        List<CrmMarketingInteraction> interactions = interactionRepository.findTop50ByOrderByCreatedAtDesc();

        // 2. Gom tất cả leadId lại thành 1 Set để query lấy tên trong 1 lần duy nhất (Tối ưu hiệu năng)
        Set<Long> leadIds = interactions.stream()
                .map(CrmMarketingInteraction::getLeadId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 3. Lấy tên Khách hàng từ bảng crm_leads và đưa vào Map
        Map<Long, String> leadNameMap = new HashMap<>();
        if (!leadIds.isEmpty()) {
            List<CrmLead> leads = leadRepository.findAllById(leadIds);
            for (CrmLead lead : leads) {
                leadNameMap.put(lead.getId(), lead.getFullName());
            }
        }

        // 4. Map dữ liệu trả về cho Frontend (Tạo JSON thủ công để có key "leadName")
        List<Map<String, Object>> result = new ArrayList<>();
        for (CrmMarketingInteraction act : interactions) {
            Map<String, Object> dto = new HashMap<>();
            dto.put("id", act.getId());
            dto.put("leadId", act.getLeadId());
            dto.put("interactionType", act.getInteractionType());
            dto.put("interactedAt", act.getInteractedAt());

            // Trong Vue đang gọi act.description, mình map từ trường details của Entity sang
            dto.put("description", act.getDetails());

            // Lấy tên từ Map, nếu không tìm thấy thì để mặc định
            String fullName = leadNameMap.getOrDefault(act.getLeadId(), "Khách hàng");
            dto.put("leadName", fullName);

            result.add(dto);
        }

        return result;
    }
}