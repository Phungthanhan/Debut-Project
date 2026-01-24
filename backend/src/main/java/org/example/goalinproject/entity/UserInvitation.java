package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "user_invitations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserInvitation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String token;

    // Lưu danh sách ID các role muốn gán dưới dạng chuỗi (VD: "1,2,5")
    // Hoặc dùng @ElementCollection nếu muốn chuẩn JPA
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "invitation_role_ids", joinColumns = @JoinColumn(name = "invitation_id"))
    @Column(name = "role_id")
    private List<Long> roleIds;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    private String status; // PENDING, ACCEPTED, EXPIRED

    @CreationTimestamp
    private LocalDateTime createdAt;
}