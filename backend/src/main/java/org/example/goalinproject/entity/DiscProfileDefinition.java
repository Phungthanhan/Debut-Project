package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "disc_profile_definitions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscProfileDefinition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "profile_code", unique = true, nullable = false)
    private String profileCode; // VD: "HIGH_D", "I_S"

    @Column(name = "profile_name", nullable = false)
    private String profileName; // VD: "Người Tiên Phong"

    @Column(name = "overview", columnDefinition = "TEXT")
    private String overview;

    @Column(name = "strengths", columnDefinition = "TEXT")
    private String strengths;

    @Column(name = "weaknesses", columnDefinition = "TEXT")
    private String weaknesses;

    @Column(name = "communication_style", columnDefinition = "TEXT")
    private String communicationStyle;

    @Column(name = "value_to_team", columnDefinition = "TEXT")
    private String valueToTeam;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}