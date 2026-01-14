package org.example.goalinproject.entity;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.enums.InstructorApplicationStatus;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Entity
@Table(name = "instructor_applications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstructorApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Người nộp đơn làm instructor
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * Trạng thái duyệt hồ sơ
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private InstructorApplicationStatus status;

    /**
     * Kết quả check CV (AI / hệ thống chấm)
     * Mapping JSONB
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "cv_check_result", columnDefinition = "jsonb")
    private JsonNode cvCheckResult;

    /**
     * Thời điểm tạo hồ sơ
     */
    @Column(name = "created_at", insertable = false, updatable = false) // DB tự sinh
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false) // DB tự sinh
    private LocalDateTime updatedAt;
}
