package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.disc.enums.VerificationChannel;// Import Enum vừa tạo

import java.time.LocalDateTime;

@Entity
@Table(name = "verification_codes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerificationCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Thay vì 'email', giờ là 'identifier' để chứa cả Email hoặc SĐT
    @Column(name = "identifier", nullable = false)
    private String identifier;

    // Kênh gửi: EMAIL hoặc SMS
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 20)
    private VerificationChannel channel;

    @Column(name = "code", nullable = false, length = 10)
    private String code;

    // Đếm số lần nhập sai
    @Column(name = "attempt_count")
    private Integer attemptCount = 0;

    // Đánh dấu đã sử dụng chưa (thay vì xóa bản ghi)
    @Column(name = "is_used")
    private Boolean isUsed = false;

    @Column(name = "expiry_time", nullable = false)
    private LocalDateTime expiryTime;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", nullable = false, length = 50)
    private VerificationPurpose purpose;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.attemptCount == null) {
            this.attemptCount = 0;
        }
        if (this.isUsed == null) {
            this.isUsed = false;
        }
    }

    public enum VerificationPurpose {
        LOGIN,
        FORGOT_PASSWORD,
        VERIFY_ACCOUNT,
        EXPORT_EXCEL, // 🌟 Thêm mục đích xuất Excel
        ADD_SALE_MEMBER
    }
}

