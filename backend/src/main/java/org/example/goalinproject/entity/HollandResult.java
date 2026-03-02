package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "holland_results")
public class HollandResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "attempt_id", nullable = false)
    private Long attemptId;

    @Column(name = "holland_code", length = 3)
    private String hollandCode;

    @Column(name = "r_score")
    private Integer rScore = 0;

    @Column(name = "i_score")
    private Integer iScore = 0;

    @Column(name = "a_score")
    private Integer aScore = 0;

    @Column(name = "s_score")
    private Integer sScore = 0;

    @Column(name = "e_score")
    private Integer eScore = 0;

    @Column(name = "c_score")
    private Integer cScore = 0;
}
