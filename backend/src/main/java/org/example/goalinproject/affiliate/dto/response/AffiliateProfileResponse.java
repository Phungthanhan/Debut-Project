package org.example.goalinproject.affiliate.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class AffiliateProfileResponse {
    private String fullName;
    private String phone;
    private Long currentPathId;
    private String currentPathName;
    private Boolean isCompletedIntro;
    private LocalDateTime pathDeadlineAt;
    private Long userId;
    private String rank;
    private String kycStatus;
    private String referralLink;
    private Integer progress;
    private Integer completedCourses;
    private Integer totalCourses;
    private BigDecimal avgScore;
    private String quizStatus;
    private Boolean isPassed;
    private BigDecimal quizScore;
}
