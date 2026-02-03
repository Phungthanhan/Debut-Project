package org.example.goalinproject.enrollment.model.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class PackageDetailResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer targetStudentCount;
    private String classTypeName;

    // Danh sách lớp đang mở thuộc gói này
    private List<ClassResponse> availableClasses;
}