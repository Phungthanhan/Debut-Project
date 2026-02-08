package org.example.goalinproject.promotion.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoucherCondition {
    // 1. Chỉ áp dụng cho các gói dịch vụ/lớp học cụ thể (VD: Chỉ gói Java)
    private List<Long> allowedPackageIds;

    // 2. Chỉ áp dụng cho email tên miền cụ thể (VD: @fpt.edu.vn)
    private List<String> allowedEmailDomains;

    // 3. Chỉ áp dụng cho phương thức thanh toán (VD: VNPAY)
    private List<String> allowedPaymentMethods;

    // 4. Chỉ áp dụng cho User mới (chưa từng thanh toán thành công)
    private Boolean isNewUserOnly;
}