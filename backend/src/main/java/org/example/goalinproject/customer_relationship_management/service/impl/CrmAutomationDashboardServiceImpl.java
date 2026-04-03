package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.service.CrmAutomationDashboardService;
import org.example.goalinproject.entity.CrmMarketingInteraction;
import org.example.goalinproject.repository.CrmAutomationEnrollmentRepository;
import org.example.goalinproject.repository.CrmBlacklistRepository;
import org.example.goalinproject.repository.CrmMarketingInteractionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CrmAutomationDashboardServiceImpl implements CrmAutomationDashboardService {

    private final CrmAutomationEnrollmentRepository enrollmentRepository;
    private final CrmMarketingInteractionRepository interactionRepository;
    private final CrmBlacklistRepository blacklistRepository;

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getGlobalMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        // Gọi các hàm Native Query/JPQL mà bác đã khai báo ở các file Repository
        metrics.put("activeLeadsInWorkflow", enrollmentRepository.countActiveEnrollments());
        metrics.put("messagesSentToday", interactionRepository.countMessagesSentToday());
        metrics.put("totalBlacklisted", blacklistRepository.count());

        return metrics;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CrmMarketingInteraction> getRecentActivities() {
        // Trả về 50 log mới nhất để hiển thị Feed Realtime
        return interactionRepository.findTop50ByOrderByCreatedAtDesc();
    }
}
