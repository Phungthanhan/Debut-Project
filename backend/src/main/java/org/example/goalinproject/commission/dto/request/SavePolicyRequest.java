package org.example.goalinproject.commission.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SavePolicyRequest {
    // Truyền ID để Cập nhật, không truyền để Tạo mới
    private Long id;

    @NotBlank(message = "Tên chính sách không được để trống")
    private String name;

    @JsonProperty("start_date")
    private LocalDateTime startDate;

    @JsonProperty("end_date")
    private LocalDateTime endDate;

    @JsonProperty("is_active")
    private Boolean isActive;
}
