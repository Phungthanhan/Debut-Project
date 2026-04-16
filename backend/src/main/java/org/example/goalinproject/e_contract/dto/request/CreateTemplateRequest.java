package org.example.goalinproject.e_contract.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateTemplateRequest {
    @NotBlank
    private String code; // VD: AFFILIATE_V1
    @NotBlank
    private String name; // VD: Hợp đồng CTV
    @NotBlank
    private String mappingConfig; // Chuỗi JSON tọa độ
}
