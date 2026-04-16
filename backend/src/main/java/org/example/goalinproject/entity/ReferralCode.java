package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "referral_codes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReferralCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    // 🔥 REFACTOR: Thay User object bằng ownerId
    // Bỏ @JsonIgnoreProperties vì không còn object user để ignore
    @Column(name = "owner_user_id", nullable = false)
    private Long ownerId;

    @Column(name = "usage_count")
    private Integer usageCount;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "owner_role")
    private String ownerRole;
}