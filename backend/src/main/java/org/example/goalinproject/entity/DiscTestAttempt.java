package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.disc.enums.DiscAttemptStatus;
import org.example.goalinproject.disc.enums.DiscResultLevel;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "disc_test_attempts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscTestAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Vẫn giữ Relation với DiscTest vì nó là Aggregate Root của module này (Cần thiết)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disc_test_id", nullable = false)
    private DiscTest discTest;

    // --- THAY ĐỔI Ở ĐÂY: Dùng Raw ID cho User ---
    // Không @ManyToOne User user nữa. Giúp query nhẹ hơn rất nhiều.
    @Column(name = "user_id", nullable = false)
    private Long userId;
    // --------------------------------------------

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DiscAttemptStatus status;

    // --- CÁC CỘT JSONB (Giữ nguyên) ---
    @Column(name = "raw_score", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> rawScore;

    @Column(name = "basic_result", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> basicResult;

    @Column(name = "draft_data", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> draftData;

    @Enumerated(EnumType.STRING)
    @Column(name = "result_level")
    private DiscResultLevel resultLevel;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "report_pdf_path")
    private String reportPdfPath;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) this.status = DiscAttemptStatus.DRAFT;
        if (this.resultLevel == null) this.resultLevel = DiscResultLevel.NONE;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}