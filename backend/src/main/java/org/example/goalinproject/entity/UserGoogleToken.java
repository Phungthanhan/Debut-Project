package org.example.goalinproject.entity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_google_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserGoogleToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private Long userId; // ID của giảng viên trong hệ thống của bạn

    @Column(columnDefinition = "TEXT")
    private String accessToken; // Token dùng 1 lần (sống 1 giờ)

    @Column(columnDefinition = "TEXT")
    private String refreshToken; // Token vĩnh viễn (QUAN TRỌNG NHẤT)

    private Long expirationTime; // Thời gian hết hạn của accessToken
}
