package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "feature_flags")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeatureFlag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "feature_key", unique = true, nullable = false)
    private String featureKey;

    private String description;

    @Column(name = "is_enabled")
    private Boolean isEnabled; // Wrapper Boolean sinh ra getIsEnabled()

    private String environment; // dev, prod
}