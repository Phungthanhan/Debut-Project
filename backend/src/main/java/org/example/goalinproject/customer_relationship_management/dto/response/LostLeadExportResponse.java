package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class LostLeadExportResponse {
    private String studentName;
    private String phone;
    private String utmSource;
    private BigDecimal expectedRevenue;
    private LocalDateTime lostDate; // Lấy từ updatedAt
    private String assigneeName;
    private String lostReason; // 🌟 TRƯỜNG QUAN TRỌNG NHẤT
}
