package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "class_types")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private EClassType code;

    private String name;
    private String description;

    @Column(name = "is_paid")
    private Boolean isPaid;

    @Column(name = "is_public")
    private Boolean isPublic;

    public enum EClassType { WORKSHOP, CLASS, COACHING_1_1, INTERNAL }
}
