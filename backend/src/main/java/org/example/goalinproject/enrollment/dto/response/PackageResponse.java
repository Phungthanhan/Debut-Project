package org.example.goalinproject.enrollment.dto.response; // 👈 Package chuẩn

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.enrollment.enums.EClassType;

import java.math.BigDecimal;

@Data
@Builder
public class PackageResponse {
    private Long id;
    private String name;
    private String code;
    private BigDecimal price;

    @JsonProperty("discount_price")
    private BigDecimal discountPrice;
    private String thumbnailUrl;

    private String description;

    @JsonProperty("target_student_count")
    private Integer targetStudentCount;

    @JsonProperty("is_popular")
    private Boolean isPopular;

    @JsonProperty("class_type_name")
    private String classTypeName;
    private EClassType classTypeCode;
}