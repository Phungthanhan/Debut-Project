package org.example.goalinproject.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // 🔥 Import cái này
import com.fasterxml.jackson.annotation.JsonProperty;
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

    // 🔥 SỬA QUAN TRỌNG: Thêm @JsonIgnoreProperties
    // Ý nghĩa: Khi lấy User này, bỏ qua các trường "roles", "password", "tokens"
    // để tránh vòng lặp vô hạn và bảo mật.
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_user_id")
    @JsonIgnoreProperties({"roles", "password", "tokens", "hibernateLazyInitializer", "handler"})
    private User owner;

    @Column(name = "usage_count")
    private Integer usageCount;

    @Column(name = "is_active")
    private Boolean isActive;

    // Getter ảo để lấy email cho Frontend tiện dùng
    @JsonProperty("ownerEmail")
    public String getOwnerEmail() {
        return owner != null ? owner.getEmail() : "Unknown";
    }
}