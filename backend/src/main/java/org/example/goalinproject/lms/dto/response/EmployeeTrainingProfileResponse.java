package org.example.goalinproject.lms.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeTrainingProfileResponse {
    private String currentRank;
    private BigDecimal currentKpi;
    private BigDecimal highestQuizScore;
    private int passedQuizzesCount;
    private List<BadgeDto> badges;
    private List<CertificateDto> certificates;

    @Data
    @Builder
    public static class BadgeDto {
        private Long badgeId;
        private String name;
        private String description;
        private String iconUrl;
        private LocalDateTime earnedAt;
    }

    @Data
    @Builder
    public static class CertificateDto {
        private Long certificateId;
        private Long courseId;
        private String courseName;
        private String certificateUrl;
        private String certificateCode;
        private LocalDateTime issuedAt;
    }
}
