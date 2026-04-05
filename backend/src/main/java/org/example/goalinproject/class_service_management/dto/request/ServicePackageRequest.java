package org.example.goalinproject.class_service_management.dto.request;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ServicePackageRequest {
    private String code;
    private String name;
    private String description;
    private Long classTypeId;
    private BigDecimal defaultPrice;
    private Integer targetStudentCount;
    private Integer minStudentCount;
    private Boolean isPublic;
    private List<String>images;
    private Long feedbackFormId;
}
