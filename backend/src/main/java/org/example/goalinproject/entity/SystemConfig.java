package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "system_configs")
@Data
public class SystemConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String key;

    private String value;
    private String description;
    private String groupName;
}