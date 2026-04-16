package org.example.goalinproject.class_service_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstructorProfileDTO {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String avatar;
    private String phone;
    private String expertise;
    private String bio;

    // 👇 TRƯỜNG MỚI: Điểm tín nhiệm (Ranking)
    private Integer rankingScore;
}