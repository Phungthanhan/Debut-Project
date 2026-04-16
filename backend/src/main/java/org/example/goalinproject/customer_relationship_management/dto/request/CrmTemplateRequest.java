package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class CrmTemplateRequest {
    private String name;
    private String type;
    private String channel; // EMAIL, ZALO, SMS
    private String content;
    private List<String> requiredVariables;// {"name": "Tên khách", "code": "Mã giảm giá"}
    private String providerTemplateId;
    private String subject;
    private Boolean isActive;
}