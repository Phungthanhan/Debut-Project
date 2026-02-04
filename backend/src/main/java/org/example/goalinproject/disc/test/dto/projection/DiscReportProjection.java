package org.example.goalinproject.disc.test.dto.projection;

import java.time.LocalDateTime;

public interface DiscReportProjection {
    Long getReportId();
    Long getAttemptId();
    String getUserName();
    String getEmail();
    String getDominantType(); // Hứng kết quả JSON ->> text
    String getTargetType();   // Hứng String từ DB
    String getStatus();       // Hứng String từ DB
    LocalDateTime getCreatedAt();
}
