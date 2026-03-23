package org.example.goalinproject.crm.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SaleStaffResponseDto {
    private Long id;
    private String fullName;
    private String email;
    private Boolean isAutoReceive;
}