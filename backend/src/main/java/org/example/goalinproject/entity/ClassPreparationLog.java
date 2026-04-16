package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "class_preparation_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class ClassPreparationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- LOGICAL FOREIGN KEYS (Lưu ID để linh hoạt) ---

    @Column(name = "class_id")
    private Long classId;

    @Column(name = "coaching_session_id")
    private Long coachingSessionId;

    // --- CONTENT & METADATA ---

    @Column(name = "ai_suggestion_content", columnDefinition = "TEXT")
    private String aiSuggestionContent; // Lưu Markdown dài từ AI

    @Column(name = "data_checksum", length = 255)
    private String dataChecksum; // Mã băm để kiểm tra thay đổi (Cache Key)

    // --- TIME ---

    @CreatedDate
    @Column(name = "generated_at", updatable = false)
    private LocalDateTime generatedAt;

    /**
     * Helper method để kiểm tra log này thuộc về Class hay Coaching
     */
    public boolean isForClass() {
        return this.classId != null;
    }
}
