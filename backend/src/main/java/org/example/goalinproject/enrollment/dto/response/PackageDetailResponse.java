// backend/src/main/java/org/example/goalinproject/enrollment/dto/response/PackageDetailResponse.java
package org.example.goalinproject.enrollment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageDetailResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer targetStudentCount;
    private String classTypeName;

    // --- CÁC TRƯỜNG MỚI ĐỂ TĂNG ĐỘ UY TÍN ---
    private String thumbnailUrl;
    private Integer totalEnrolled;
    private String difficultyLevel;

    // Top Mentors làm Social Proof nếu lớp chưa có GV
    private List<ExpertProfileResponse> topMentors;

    // Danh sách lớp đang mở
    private List<ClassResponse> availableClasses;
}