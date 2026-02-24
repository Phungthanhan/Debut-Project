package org.example.goalinproject.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.workshop_management.enums.WorkshopProposalStatus;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Entity
@Table(name = "workshop_proposals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkshopProposal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Enumerated(EnumType.STRING) // Bắt buộc để lưu chữ HOA vào DB
    private WorkshopProposalStatus status;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "instructor_id")
    @JsonIgnore
    private InstructorProfile instructorId;

    @Column(name = "topic", length = Integer.MAX_VALUE)
    private String topic;

    @Column(name = "description", length = Integer.MAX_VALUE)
    private String description;

    @Column(name = "proposed_date")
    private OffsetDateTime proposedDate;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Column(name = "outline", length = Integer.MAX_VALUE)
    private String outline;

    @Column(name = "thumbnail_url")
    private String thumbnailUrl;

    @Column(name = "materials_url")
    private String materialsUrl;

    @Column(name = "rejection_reason", length = Integer.MAX_VALUE)
    private String rejectionReason;

    @Column(name = "approved_class_id")
    private Long approvedClassId;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "feedback_form_id", nullable = false)
    @JsonIgnore
    private FeedbackForm feedbackForm;

}