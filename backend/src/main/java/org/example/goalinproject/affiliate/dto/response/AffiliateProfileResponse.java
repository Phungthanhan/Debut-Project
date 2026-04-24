package org.example.goalinproject.affiliate.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.lms.dto.response.ActivePathDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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
    private List<ActivePathDto> activePaths;
}
