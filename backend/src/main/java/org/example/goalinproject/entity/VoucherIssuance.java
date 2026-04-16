package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "voucher_issuances")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoucherIssuance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🔥 REFACTOR: Thay Voucher object bằng voucherId
    @Column(name = "voucher_id", nullable = false)
    private Long voucherId;

    // 🔥 REFACTOR: Thay StudentProfiles object bằng studentId
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "issued_reason")
    private String issuedReason;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}