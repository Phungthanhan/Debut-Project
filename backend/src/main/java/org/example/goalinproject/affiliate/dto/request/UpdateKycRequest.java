package org.example.goalinproject.affiliate.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateKycRequest {

    @NotBlank(message = "Số CMND/CCCD không được để trống")
    private String idCardNumber;

    private String taxCode; // Mã số thuế có thể không bắt buộc tùy công ty

    @NotNull(message = "Vui lòng xác nhận điều khoản dịch vụ")
    @AssertTrue(message = "Bạn phải đồng ý với điều khoản dịch vụ để tiếp tục")
    private Boolean tosAccepted;
}
