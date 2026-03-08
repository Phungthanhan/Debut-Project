package org.example.goalinproject.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "permissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name; // Tên hiển thị (VD: Tạo bài test DISC)

    @Column(name = "code", nullable = false, unique = true)
    private String code; // Mã dùng trong code (VD: DISC_TEMPLATE_CREATE)

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "group_name")
    private String groupName;

    @Column(name = "created_at", insertable = false, updatable = false) // DB tự sinh
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false) // DB tự sinh
    private LocalDateTime updatedAt;

    @ManyToMany(mappedBy = "permissions")
    @ToString.Exclude // Prevent infinite recursion
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private Set<Role> roles;
}