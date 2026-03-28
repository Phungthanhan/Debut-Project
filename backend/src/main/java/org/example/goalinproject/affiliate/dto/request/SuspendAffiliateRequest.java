package org.example.goalinproject.affiliate.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SuspendAffiliateRequest {

    @NotNull(message = "Trạng thái khóa không được để trống")
    @JsonProperty("is_suspended") // Map chuẩn xác với JSON key bạn yêu cầu
    private Boolean isSuspended;

    private String reason;
}
