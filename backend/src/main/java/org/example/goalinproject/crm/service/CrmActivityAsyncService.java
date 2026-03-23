// src/main/java/org/example/goalinproject/crm/service/CrmActivityAsyncService.java
package org.example.goalinproject.crm.service;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.CrmActivity;
import org.example.goalinproject.repository.CrmActivityRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CrmActivityAsyncService {

    private final CrmActivityRepository activityRepository;

    // 🔥 Gắn đích danh Bean "taskExecutor" có sẵn trong hệ thống
    @Async("taskExecutor")
    public void logStageChangeAsync(Long leadId, String oldStage, String newStage, Long userId) {
        CrmActivity log = CrmActivity.builder()
                .leadId(leadId) // 🔥 Đã sửa từ .lead() thành .leadId() để khớp với Entity
                .activityType("STAGE_CHANGED")
                .content(String.format("Đã kéo thẻ từ %s sang %s", oldStage, newStage))
                .createdBy(userId)
                .build();
        activityRepository.save(log);

        // Bạn có thể in ra console để chứng minh nó đang chạy trên luồng AI-Thread-
        System.out.println("Đã ghi log thành công trên luồng: " + Thread.currentThread().getName());
    }
}