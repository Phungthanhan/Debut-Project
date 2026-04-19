package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_term_acceptances")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserTermAcceptance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long termId;

    private LocalDateTime acceptedAt;
    private String ipAddress;

    @PrePersist
    protected void onCreate() {
        acceptedAt = LocalDateTime.now();
    }   
}
