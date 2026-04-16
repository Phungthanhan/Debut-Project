package org.example.goalinproject.class_service_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentDTO {
    private Long id;        // ID của User
    private String email;   // Lấy từ bảng User
    private String fullName; // Lấy từ bảng StudentProfile
    private String avatar;   // Lấy từ bảng StudentProfile
    private String phone;    // (Tùy chọn)
}