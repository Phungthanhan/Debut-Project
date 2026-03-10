package org.example.goalinproject.repository;

import org.example.goalinproject.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Page<Notification> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);


    Page<Notification> findByUserIdAndDeletedAtIsNull(Long userId, Pageable pageable);

    Page<Notification> findByUserIdAndIsReadAndDeletedAtIsNull(Long userId, boolean isRead, Pageable pageable);

    long countByUserIdAndIsReadFalseAndDeletedAtIsNull(Long userId);

    Notification findByIdAndUserId(Long id, Long userId);

    Optional<Notification> findByIdAndUserIdAndDeletedAtIsNull(Long id, Long userId);

    // --- CÁC HÀM UPDATE ---

    // Đã đổi n.user.id thành n.userId
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.updatedAt = :now WHERE n.userId = :userId AND n.id IN :ids AND n.deletedAt IS NULL")
    int markListAsRead(@Param("userId") Long userId, @Param("ids") List<Long> ids, @Param("now") LocalDateTime now);

    // Đã đổi n.user.id thành n.userId
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.updatedAt = :now WHERE n.userId = :userId AND n.isRead = false AND n.deletedAt IS NULL")
    int markAllAsRead(@Param("userId") Long userId, @Param("now") LocalDateTime now);
}
