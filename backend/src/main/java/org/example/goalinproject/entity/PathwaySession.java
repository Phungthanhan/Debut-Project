package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "pathway_sessions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PathwaySession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pathway_id", nullable = false)
    private Long pathwayId;

    @Column(name = "blueprint_id", nullable = false)
    private Long blueprintId;

    @Column(name = "session_index", nullable = false)
    private Integer sessionIndex;
}
