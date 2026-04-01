package org.example.goalinproject.lms.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class BulkAssignPathRequest {
    private List<Long> userIds; // Danh sách ID các CTV cần gán
    private Long pathId;        // ID của Lộ trình (nếu null là gỡ hàng loạt)
}