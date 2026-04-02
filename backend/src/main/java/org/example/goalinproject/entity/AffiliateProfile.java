package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "affiliate_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AffiliateProfile {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "parent_id")
    private Long parentId;

    @Column(name = "lineage_path", length = 1000)
    private String lineagePath;

    @Column(name = "rank_id")
    private Long rankId;

    @Column(name = "full_name", length = 255)
    private String fullName;

    @Column(name = "phone", length = 255)
    private String phone;

    @Column(name = "id_card_number", length = 50)
    private String idCardNumber;

    @Column(name = "tax_code", length = 50)
    private String taxCode;

    // 🔥 THÊM MỚI: Link ảnh CCCD (Chỉ lưu đường dẫn URL)
    @Column(name = "id_card_front_url", length = 500)
    private String idCardFrontUrl;

    @Column(name = "id_card_back_url", length = 500)
    private String idCardBackUrl;

    // 🔥 THÊM MỚI: Thông tin Ngân hàng
    @Column(name = "bank_name", length = 100)
    private String bankName;

    @Column(name = "bank_account_number", length = 50)
    private String bankAccountNumber;

    @Column(name = "bank_account_name", length = 100)
    private String bankAccountName;

    @Column(name = "bank_branch", length = 255)
    private String bankBranch;

    @Column(name = "kyc_status", length = 50)
    @Builder.Default
    private String kycStatus = "PENDING";

    @Column(name = "tos_accepted_at")
    private LocalDateTime tosAcceptedAt;

    @Column(name = "joined_at", updatable = false, insertable = false)
    private LocalDateTime joinedAt;

    @UpdateTimestamp
    @Column(name = "updated_at", insertable = false)
    private LocalDateTime updatedAt;

    // Nối với bảng lộ trình học tập
    @Column(name = "learning_path_id")
    private Long learningPathId;

    // 🔥 THÊM MỚI: Cờ kiểm tra đã hoàn thành lộ trình mở đầu chưa
    @Column(name = "is_completed_intro")
    @Builder.Default
    private Boolean isCompletedIntro = false;


    // 🔥 THÊM MỚI: Theo dõi Deadline học tập
    @Column(name = "path_assigned_at")
    private LocalDateTime pathAssignedAt;

    @Column(name = "path_deadline_at")
    private LocalDateTime pathDeadlineAt;

    // 🔥 THÊM MỚI: GAMIFICATION - Tổng điểm kinh nghiệm tích lũy
    @Column(name = "total_exp")
    @Builder.Default
    private Integer totalExp = 0;
}