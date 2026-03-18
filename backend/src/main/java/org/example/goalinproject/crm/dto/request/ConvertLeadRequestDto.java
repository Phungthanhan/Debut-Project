package org.example.goalinproject.crm.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ConvertLeadRequestDto {

    @NotNull(message = "Vui lòng chọn lớp học để ghi danh")
    private Long classId;

    @NotNull(message = "Vui lòng nhập giá chốt cuối cùng")
    private BigDecimal finalPrice;
}