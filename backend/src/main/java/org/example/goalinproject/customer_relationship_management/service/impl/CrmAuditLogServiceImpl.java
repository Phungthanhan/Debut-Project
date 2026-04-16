package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.service.CrmAuditLogService;
import org.example.goalinproject.entity.CrmAuditLog;
import org.example.goalinproject.repository.CrmAuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CrmAuditLogServiceImpl implements CrmAuditLogService {

    private final CrmAuditLogRepository crmAuditLogRepository;

    // 🌟 REQUIRES_NEW sẽ dừng Transaction hiện tại (readOnly) lại,
    // mở 1 Transaction mới hoàn toàn để INSERT log, xong rồi mới chạy tiếp.
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logActionRequiresNew(CrmAuditLog log) {
        crmAuditLogRepository.save(log);
    }
}
