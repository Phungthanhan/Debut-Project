package org.example.goalinproject.crm.dto.request;

import lombok.Data;

@Data
public class SendSingleEmailRequestDto {
    private Long templateId;
    private Long studentId;
}