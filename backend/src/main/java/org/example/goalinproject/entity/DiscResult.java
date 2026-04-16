package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "disc_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Link tới lượt làm bài (Quan hệ 1-1 hoặc N-1 tùy logic, thường là 1-1 với Attempt đã chấm điểm)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disc_test_attempt_id", nullable = false)
    private DiscTestAttempt attempt; // Bạn cần đảm bảo đã có Entity DiscTestAttempt

    @Column(name = "dominant_type")
    private String dominantType; // D, I, S, C

    @Column(name = "secondary_type")
    private String secondaryType;

    // Pattern biểu đồ
    @Column(name = "graph_1_pattern")
    private String graph1Pattern;

    @Column(name = "graph_2_pattern")
    private String graph2Pattern;

    @Column(name = "graph_3_pattern")
    private String graph3Pattern;

    // Điểm số cụ thể
    @Column(name = "d_score")
    private Integer dScore;

    @Column(name = "i_score")
    private Integer iScore;

    @Column(name = "s_score")
    private Integer sScore;

    @Column(name = "c_score")
    private Integer cScore;

    // Link tới bài giải thích chi tiết
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matched_profile_id")
    private DiscProfileDefinition matchedProfile;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}