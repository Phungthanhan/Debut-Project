package org.example.goalinproject.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "class_change_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClassChangeLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "class_id", nullable = false)
    private Long classId;

    @Column(name = "editor_id", nullable = false)
    private Long editorId;

    @Column(name = "editor_name")
    private String editorName;

    @Column(name = "action_type", length = 50)
    private String actionType; // CREATE, UPDATE, DELETE

    @Column(name = "field_changed")
    private String fieldChanged;

    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    // 🔥 FIX: Bỏ insertable/updatable = false để Java tự lưu time
    // Thêm JsonFormat để API trả về định dạng chuẩn, tránh lỗi Invalid Date trên Vue
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "timestamp")
    private LocalDateTime timestamp;

    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
}