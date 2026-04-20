package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "class_bookings")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ClassBooking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "blueprint_id", nullable = false)
    private Long blueprintId;

    @Column(name = "pathway_id", nullable = false)
    private Long pathwayId;

    @Column(name = "matched_class_id")
    private Long matchedClassId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private BookingStatus status;

    @Column(name = "deposit_amount")
    private BigDecimal depositAmount;

    @Column(name = "discount_amount")
    private BigDecimal discountAmount;

    @Column(name = "target_session_index")
    private Integer targetSessionIndex;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // 🔥 BỔ SUNG TRƯỜNG NÀY ĐỂ TRACK THỜI GIAN CHỜ CHUẨN XÁC
    @Column(name = "waiting_since")
    private LocalDateTime waitingSince;

    @Column(name = "is_fully_paid")
    @Builder.Default
    private Boolean isFullyPaid = false;
}
