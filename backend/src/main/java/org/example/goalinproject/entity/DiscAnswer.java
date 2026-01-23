package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "disc_answers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Thay vì @ManyToOne DiscTestAttempt
    @Column(name = "disc_test_attempt_id", nullable = false)
    private Long discTestAttemptId;

    // Thay vì @ManyToOne DiscQuestion
    @Column(name = "question_id", nullable = false)
    private Long questionId;

    // Thay vì @ManyToOne DiscOption
    @Column(name = "most_option_id")
    private Long mostOptionId;

    @Column(name = "least_option_id")
    private Long leastOptionId;
}