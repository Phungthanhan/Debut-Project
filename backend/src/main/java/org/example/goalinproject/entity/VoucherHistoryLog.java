// backend/src/main/java/org/example/goalinproject/entity/VoucherHistoryLog.java
package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "voucher_history_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoucherHistoryLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "voucher_id", nullable = false)
    private Long voucherId;

    @Column(name = "voucher_issuance_id")
    private Long voucherIssuanceId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "action", nullable = false, length = 50)
    private String action; // Ví dụ: 'APPLIED' (Đã áp dụng), 'RESTORED' (Phục hồi), 'REVOKED' (Thu hồi)

    @Column(name = "reference_txn_id")
    private Long referenceTxnId;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}