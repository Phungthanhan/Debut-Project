package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "feedback_responses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackResponse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "class_id")
    private Long classId;

    @Column(name = "instructor_id")
    private Long instructorId;

    @Column(name = "form_id")
    private Long formId;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "target_type")
    private String targetType;

    @Column(name = "class_rating")
    private Double classRating;

    @Column(name = "class_rating_reason", columnDefinition = "TEXT")
    private String classRatingReason;
}
