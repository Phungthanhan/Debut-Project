package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.customer_relationship_management.dto.request.LeadExcelRowDto;
import java.util.List;

@Data
@Builder
public class ImportAnalyzeResponse {
    private int totalRows;
    // Mâm 1: Hợp lệ (Sẵn sàng tạo mới)
    private List<LeadExcelRowDto> validRows;
    // Mâm 2: Trùng lặp (Cần Admin nhìn mặt đặt tên)
    private List<DuplicateConflictDto> conflictRows;
    // Mâm 3: Lỗi (Thiếu SĐT, Tên)
    private List<String> errorDetails;
}
