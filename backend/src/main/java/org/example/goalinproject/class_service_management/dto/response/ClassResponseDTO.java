package org.example.goalinproject.class_service_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClassResponseDTO {
    private Long id;
    private String title;
    private String status;
    private BigDecimal price;
    private Integer currentStudents;
    private Integer targetStudentCount;
    private LocalDateTime registrationDeadline;

    // Thông tin Giảng viên (Đã có)
    private InstructorInfo instructor;

    // 🔥 THÊM MỚI: Thông tin Owner (Người tạo)
    private OwnerInfo owner;

    @Data
    @AllArgsConstructor
    public static class InstructorInfo {
        private Long id;
        private String fullName;
    }

    // 🔥 Class con chứa info Owner
    @Data
    @AllArgsConstructor
    public static class OwnerInfo {
        private Long id;
        private String email;
        private String fullName;
    }
}