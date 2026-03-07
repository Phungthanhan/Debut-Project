package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.goalinproject.disc.enums.ReportStatus;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "disc_detailed_reports")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscDetailedReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "disc_test_attempt_id", nullable = false, unique = true)
    private Long discTestAttemptId;

    // Nội dung AI sinh ra (Bản nháp) - Lưu JSON
    @Column(name = "ai_generated_content", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> aiGeneratedContent;

    // Nội dung con người đã sửa (Bản chính thức) - Lưu JSON
    @Column(name = "human_edited_content", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> humanEditedContent;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ReportStatus status;

    @Column(name = "reviewed_by")
    private Long reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    // Log lỗi nếu AI chạy thất bại
    @Column(name = "error_log", columnDefinition = "TEXT")
    private String errorLog;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "locked_by")
    private Long lockedBy; // ID của admin đang sửa

    @Column(name = "holland_result_id")
    private Long hollandResultId;

    @Column(name = "survey_response_id")
    private Long surveyResponseId;

    @Column(name = "locked_at")
    private LocalDateTime lockedAt; // Thời điểm khóa

    @Transient // Không lưu DB, dùng để trả về tên cho FE hiển thị
    private String lockedByName;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = ReportStatus.GENERATING; // Giá trị mặc định
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
