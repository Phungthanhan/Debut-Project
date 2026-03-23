// src/main/java/org/example/goalinproject/crm/dto/request/MoveCardRequest.java
package org.example.goalinproject.crm.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor // 🔥 Bắt buộc phải có để Spring Boot nhận JSON
@AllArgsConstructor
public class MoveCardRequest {

    // 🔥 Ép Spring Boot luôn hiểu dù FE gửi camelCase hay snake_case
    @JsonProperty("target_stage_code")
    private String targetStageCode;

    private Integer version;
}