package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
class UserTagId implements Serializable {
    private Long userId;
    private Long tagId;
}

@Entity
@Table(name = "user_tags")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@IdClass(UserTagId.class)
@EntityListeners(AuditingEntityListener.class)
public class UserTag {
    @Id
    @Column(name = "user_id")
    private Long userId;

    @Id
    @Column(name = "tag_id")
    private Long tagId;

    @CreatedDate
    @Column(name = "assigned_at", updatable = false)
    private LocalDateTime assignedAt;
}