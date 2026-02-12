package org.example.goalinproject.system_governance.service;
import org.example.goalinproject.common.response.ResponseObject;

import java.time.LocalDate;
import java.util.List;

public interface AuditLogService {

    // Hàm ghi log (giữ nguyên)
    void logAction(String action, String targetEntity, Long entityId, Object oldVal, Object newVal);

    ResponseObject<?> getAuditLogs(String search, String action, LocalDate fromDate, LocalDate toDate, int page, int limit);

    List<String> getAllActionTypes();

}