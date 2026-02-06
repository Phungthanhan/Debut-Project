package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "class_schedules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "class_id")
    private ClassEntity teachingClass;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(columnDefinition = "TEXT")
    private String recapContent;

    // recap_attachments là jsonb -> Dùng String hoặc Map cấu hình Hibernate type
    @Column(name = "recap_attachments", columnDefinition = "jsonb")
    private String recapAttachments;

    @Column(name = "is_completed")
    private Boolean isCompleted;
    @Column(name = "meeting_url")
    private String meetingUrl;
}