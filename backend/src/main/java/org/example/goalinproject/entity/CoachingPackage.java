package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "coaching_packages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoachingPackage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "credits_granted", nullable = false)
    private Integer creditsGranted;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Column(name = "is_active")
    private Boolean isActive;
}
