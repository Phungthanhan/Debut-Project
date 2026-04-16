package org.example.goalinproject.entity;

import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "marketing_budgets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarketingBudget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "channel_name", nullable = false, length = 255)
    private String channelName;

    @Column(name = "amount_spent", nullable = false, precision = 15, scale = 2)
    private BigDecimal amountSpent;

    @Column(name = "month_year", nullable = false, length = 10)
    private String monthYear;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}