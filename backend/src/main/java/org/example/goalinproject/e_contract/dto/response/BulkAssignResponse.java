package org.example.goalinproject.e_contract.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class BulkAssignResponse {
    private int successCount;
    private int skippedCount; // Số lượng bị bỏ qua do trùng (đã có PENDING) hoặc sai email
    private List<String> failedEmails; // Trả về danh sách email lỗi để Admin biết
}