package org.example.goalinproject.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.operating.dto.RecapAttachmentDto;
import org.hibernate.annotations.Type;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "class_schedules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class ClassSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- FOREIGN KEYS (ID) ---
    @Column(name = "class_id")
    private Long classId;

    @Column(name = "instructor_id")
    private Long instructorId;

    @Column(name = "operator_id")
    private Long operatorId;

    // --- TIME ---
    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    // --- RECAP ---
    @Column(name = "recap_title")
    private String recapTitle;

    @Column(name = "recap_status", length = 20)
    @Builder.Default
    private String recapStatus = "DRAFT";

    @Column(name = "recap_content", columnDefinition = "TEXT")
    private String recapContent;

    @Type(JsonType.class)
    @Column(name = "recap_attachments", columnDefinition = "jsonb")
    private List<RecapAttachmentDto> recapAttachments;

    @Column(name = "recap_sent_at")
    private LocalDateTime recapSentAt;

    // --- OPERATING ---
    @Column(name = "meeting_url", length = 250)
    private String meetingUrl;

    @Column(name = "operator_status", length = 20)
    @Builder.Default
    private String operatorStatus = "PENDING";

    @Column(name = "recording_url", length = 500)
    private String recordingUrl;

    @Column(name = "is_completed")
    @Builder.Default
    private Boolean isCompleted = false;

    // 👇 THÊM TRƯỜNG NÀY ĐỂ KHỚP VỚI REPOSITORY
    @Column(name = "is_cancelled")
    private Boolean isCancelled = false;

    @Column(name = "is_custom_meeting_link")
    private Boolean isCustomMeetingLink = false;

    @Column(name = "zalo_group_link")
    private String zaloGroupLink;

    // --- AUDIT ---
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isCancelled == null) isCancelled = false; // Default
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    //them
    @Column(name = "title")
    private String title;

    @Column(name = "google_event_id")
    private String googleEventId;

    @Column(name = "is_cohost_granted")
    private Boolean isCohostGranted;
}
