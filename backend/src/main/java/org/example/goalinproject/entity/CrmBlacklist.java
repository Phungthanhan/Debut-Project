package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "crm_blacklists")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmBlacklist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email_or_phone", nullable = false, unique = true)
    private String emailOrPhone;

    private String reason; // Ví dụ: "Bounced", "Khách yêu cầu", "Spam Report"

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
