package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.user.enums.UserStatus;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users") // Khớp tên bảng trong DB
@Getter // Thay @Data bằng Getter + Setter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Khớp với BIGSERIAL
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false) // Map cột 'password_hash' vào biến 'password'
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private UserStatus status;

    @Column(name = "must_change_password")
    private boolean mustChangePassword;

    @Column(name = "password_set_at")
    private LocalDateTime passwordSetAt;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "created_at", insertable = false, updatable = false) // DB tự sinh
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false) // DB tự sinh
    private LocalDateTime updatedAt;

    // Quan hệ Many-to-Many với Role (thông qua bảng trung gian user_roles)
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();
}