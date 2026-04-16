package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RevocationAnalyzeResponse {
    private boolean hasRevokedPipelines; // Có luồng nào bị gỡ không?
    private int affectedLeadsCount;      // Số lượng khách đang chăm bị ảnh hưởng
}
