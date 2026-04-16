package org.example.goalinproject.operating.dto.request;

import lombok.Data;

@Data
public class UpdateOperatorStatusRequest {
    private String status; // ACCEPTED hoặc REJECTED
    // [MỚI] Thêm trường này để nhận lý do từ chối
    private String reason;
}
