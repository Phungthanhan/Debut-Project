package org.example.goalinproject.disc.admin.dto.request;

import lombok.Data;

@Data
public class ApprovalRequest {
    private boolean approved; // true = Duyệt, false = Từ chối
    private String rejectReason; // Lý do nếu từ chối
}
