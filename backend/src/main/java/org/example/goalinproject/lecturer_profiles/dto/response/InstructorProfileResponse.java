package org.example.goalinproject.lecturer_profiles.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstructorProfileResponse {
    private Long id;
    private String avatar;
    private String fullName;
    private String title;
    private String email;
    private String phone;
    private String cvUrl;
    private String status;
    private String bio;
    private BigDecimal rating;
    private LocalDateTime joinDate;
    private String address;
    private List<Map<String, Object>> certificates;
}
