package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.example.goalinproject.coachinggroup.util.StringListConverter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "group_coaching_requests")
@Data
public class GroupCoachingRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "service_id", nullable = false)
    private Long serviceId;

    @Column(name = "topic_interest")
    private String topicInterest;

    @Column(name = "pain_points", columnDefinition = "TEXT")
    private String painPoints;

    @Column(name = "current_level")
    private String currentLevel; // BEGINNER, INTERMEDIATE...

    @Column(name = "priority_factor")
    private String priorityFactor; // TIME_FIRST, TOPIC_FIRST

    // Map cột JSONB sang List<String>
    @Column(name = "availability_slots", columnDefinition = "jsonb")
    @Convert(converter = StringListConverter.class)
    private List<String> availabilitySlots;

    @Column(name = "status")
    private String status; // PENDING_DEPOSIT...

    @Column(name = "deposit_transaction_id")
    private Long depositTransactionId;

    @Column(name = "matched_class_id")
    private Long matchedClassId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}