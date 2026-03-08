package org.example.goalinproject.repository;

import org.example.goalinproject.entity.GroupCoachingRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface GroupCoachingRequestRepository extends JpaRepository<GroupCoachingRequest, Long> {
    // 1. Tìm request mới nhất của user (Sắp xếp theo ngày tạo giảm dần)
    Optional<GroupCoachingRequest> findTopByUserIdOrderByCreatedAtDesc(Long userId);

    // 2. Đếm số người đang chờ (Queue) có cùng Topic và đăng ký TRƯỚC user này
    @Query("SELECT COUNT(r) FROM GroupCoachingRequest r " +
            "WHERE r.status = 'DEPOSITED_WAITING' " +
            "AND r.topicInterest = :topic " +
            "AND r.createdAt <= :createdAt")
    Integer countQueuePosition(String topic, LocalDateTime createdAt);

    // SỬA LẠI @Query: Thêm CAST(... AS string) vào chỗ check NULL
    @Query("SELECT r FROM GroupCoachingRequest r WHERE " +
            "(CAST(:status AS string) IS NULL OR r.status = :status) AND " +
            "(CAST(:topic AS string) IS NULL OR r.topicInterest LIKE %:topic%) " +
            "ORDER BY r.updatedAt ASC")
    List<GroupCoachingRequest> searchRequests(
            @Param("status") String status,
            @Param("topic") String topic
    );

    List<GroupCoachingRequest> findByMatchedClassId(Long matchedClassId);

    @Query("SELECT r FROM GroupCoachingRequest r WHERE r.status IN :statuses AND r.createdAt <= :threshold")
    List<GroupCoachingRequest> findOverdueRequests(LocalDateTime threshold, List<String> statuses);

    @Query("SELECT r FROM GroupCoachingRequest r WHERE r.status = 'MATCHED' AND r.updatedAt <= :threshold")
    List<GroupCoachingRequest> findPendingPaymentMatched(LocalDateTime threshold);
}
