package org.example.goalinproject.coachinggroup.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class RemoveMemberRequest {
    @JsonProperty("action")
    private String action; // "REFUND" (Hoàn tiền gốc) hoặc "REMOVE_ONLY" (Mất cọc/Chỉ xóa)

    @JsonProperty("reason")
    private String reason; // Bắt buộc phải có lý do
}