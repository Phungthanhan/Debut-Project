package org.example.goalinproject.promotion.dto.request;

import lombok.Data;

@Data
public class ManualIssuanceRequest {
    private Long voucherId;
    private Long studentId;
    private String reason; // VD: "Đền bù lỗi hệ thống ngày 07/02"
}