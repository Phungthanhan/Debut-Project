package org.example.goalinproject.crm.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignLeadRequestDto {
    @NotNull(message = "Sale ID không được để trống")
    private Long saleId;
}