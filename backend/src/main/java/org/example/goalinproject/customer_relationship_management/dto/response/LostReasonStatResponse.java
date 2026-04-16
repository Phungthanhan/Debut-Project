package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LostReasonStatResponse {
    private Long reasonId;
    private String reasonName; // Tên lý do rớt
    private Long count;        // Số lượng khách
    private Double percentage; // Chiếm bao nhiêu %
}