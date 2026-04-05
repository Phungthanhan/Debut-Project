package org.example.goalinproject.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.operating.dto.RecapAttachmentDto;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "coaching_slots")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoachingSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- FOREIGN KEYS (Dạng Long) ---
    @Column(name = "session_id", nullable = false)
    private Long sessionId;

    @Column(name = "operator_id")
    private Long operatorId;

    // --- TIME & INFO ---
    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "topic", length = 500)
    private String topic;

    @Column(name = "meeting_link", length = 255)
    private String meetingLink;

    @Column(name = "is_custom_meeting_link")
    private Boolean isCustomMeetingLink = false;

    @Column(name = "method", length = 50)
    @Builder.Default
    private String method = "ONLINE";

    @Column(name = "status", length = 20)
    @Builder.Default
    private String status = "SCHEDULED";

    // --- OPERATING & RECAP ---
    @Column(name = "operator_status", length = 50)
    @Builder.Default
    private String operatorStatus = "PENDING";

    @Column(name = "recording_url", length = 500)
    private String recordingUrl;

    @Column(name = "recap_title")
    private String recapTitle;

    @Column(name = "recap_content", columnDefinition = "TEXT")
    private String recapContent;

    @Type(JsonType.class)
    @Column(name = "recap_attachments", columnDefinition = "jsonb")
    private List<RecapAttachmentDto> recapAttachments;

    @Column(name = "recap_sent_at")
    private LocalDateTime recapSentAt;

    @Column(name = "recap_status", length = 20)
    private String recapStatus; // "DRAFT" hoặc "SENT"

    @Column(name = "student_mood_rating")
    private Integer studentMoodRating; // Điểm 1-10

    // --- AUDIT ---
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt; // Nên thêm cả created_at nếu chưa có

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "google_event_id")
    private String googleEventId;
}
