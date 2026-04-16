package org.example.goalinproject.affiliate.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateKycStatusRequest {

    @NotBlank(message = "Trạng thái không được để trống (VERIFIED / REJECTED)")
    private String status;

    private String note; // Lý do từ chối hoặc ghi chú duyệt
}
