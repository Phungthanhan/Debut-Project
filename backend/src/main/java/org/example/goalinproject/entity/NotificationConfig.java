package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "notification_configs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "config_key", nullable = false, unique = true)
    private String configKey; // Ví dụ: "CLASS_SCAN_WINDOW_MINUTES"

    @Column(name = "config_value", nullable = false)
    private String configValue; // Ví dụ: "120"

    @Column(name = "note")
    private String note; // Mô tả: "Thời gian quét lịch học (phút)"

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}