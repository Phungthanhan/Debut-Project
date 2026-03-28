package org.example.goalinproject.affiliate.dto.request;

import lombok.Data;

@Data
public class KycUpdateRequest {
    private String fullName;
    private String phone;
    private String idCardNumber;
    private String taxCode;

    // Thông tin ngân hàng
    private String bankName;
    private String bankAccountNumber;
    private String bankAccountName;
    private String bankBranch;

    // Các đường link URL đã được upload thành công
    private String idCardFrontUrl;
    private String idCardBackUrl;
}
