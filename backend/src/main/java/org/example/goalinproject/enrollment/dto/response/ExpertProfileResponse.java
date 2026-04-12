// backend/src/main/java/org/example/goalinproject/enrollment/dto/response/ExpertProfileResponse.java
package org.example.goalinproject.enrollment.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExpertProfileResponse {
    private Long id;
    private String fullName;
    private String avatarUrl;
    private String specialization;
    private Integer experienceYears;
    private Double ratingAvg;
}