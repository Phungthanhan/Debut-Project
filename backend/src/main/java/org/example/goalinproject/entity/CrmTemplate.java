package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "crm_templates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrmTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "brevo_template_id", unique = true, nullable = false)
    private Long brevoTemplateId; // CHÌA KHÓA: ID thật từ Brevo trả về

    @Column(nullable = false, length = 255)
    private String name; // Tên mẫu trên Brevo

    @Column(length = 255)
    private String subject; // Tiêu đề email trên Brevo

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String type = "EMAIL";

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @UpdateTimestamp
    @Column(name = "last_synced_at")
    private LocalDateTime lastSyncedAt; // Thời gian đồng bộ gần nhất
}