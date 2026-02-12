package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.user.enums.StudentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_profiles") // Lưu ý: Đảm bảo tên bảng khớp với DB (student_profile hay student_profiles)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProfiles {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name") // Đã sửa lỗi typo dư khoảng trắng "full_name "
    private String fullName;

    @Column(name = "avatar") // Đã sửa lỗi typo dư khoảng trắng "full_name "
    private String avatar;

    @Column(name = "phone")
    private String phone;

    @Column(name = "avatar")
    private String avatar;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private StudentStatus status;

    // --- [MỚI] BỔ SUNG THEO SQL ---
    @Column(name = "latest_disc_type")
    private String latestDiscType; // VD: "D", "DI"

    @Column(name = "latest_disc_date")
    private LocalDateTime latestDiscDate;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth; // [MỚI]

    @Column(name = "school_name")
    private String schoolName;     // [MỚI]
    // ------------------------------

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
    @Column(name = "latest_disc_type", length = 5)
    private String latestDiscType; // VD: "D", "DI"

    @Column(name = "latest_disc_date")
    private LocalDateTime latestDiscDate;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}