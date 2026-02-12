package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "student_class_notes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class StudentClassNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- CONTEXT (Ngữ cảnh) ---
    @Column(name = "class_id")
    private Long classId;

    @Column(name = "coaching_session_id")
    private Long coachingSessionId;

    // --- TARGET (Đối tượng) ---
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    // --- AUTHOR (Tác giả) ---
    // Chỉ lưu ID, không map quan hệ JPA
    @Column(name = "author_id", nullable = false)
    private Long authorId;

    // --- CONTENT & SETTINGS ---
    @Column(name = "note_type", length = 50)
    private String noteType; // "PEDAGOGICAL" hoặc "SALES_LEAD"

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "is_private")
    @Builder.Default
    private Boolean isPrivate = true;

    // --- AUDIT ---
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}