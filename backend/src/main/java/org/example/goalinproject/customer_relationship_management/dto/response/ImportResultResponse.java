package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ImportResultResponse {
    private int totalRows;
    private int successCount;
    private int errorCount;
    private List<String> errorDetails; // Lưu các dòng bị lỗi (VD: "Dòng 5: SĐT không hợp lệ")
}
