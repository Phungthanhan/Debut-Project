package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "admin_wallet_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminWalletLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "admin_id", nullable = false)
    private Long adminId;

    @Column(name = "admin_name")
    private String adminName;

    @Column(name = "action", nullable = false)
    private String action; // APPROVE / REJECT

    @Column(name = "withdrawal_request_id")
    private Long withdrawalRequestId;

    @Column(name = "amount")
    private BigDecimal amount;

    // 🔥 THÊM 3 TRƯỜNG NÀY ĐỂ SOI LOG CHO DỄ
    @Column(name = "target_user_name")
    private String targetUserName;

    @Column(name = "target_bank_info")
    private String targetBankInfo; // VD: "VCB - 0123456789"
    // 🔥 ---------------------------

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}