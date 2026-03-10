package org.example.goalinproject.repository;

import org.example.goalinproject.entity.NotificationQueue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationQueueRepository extends JpaRepository<NotificationQueue, Long> {

    @Query(value = """
        SELECT * FROM notification_queue n 
        WHERE n.status = 'PENDING' 
        ORDER BY n.created_at ASC 
        LIMIT :limit 
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    List<NotificationQueue> findPendingNotificationsWithLock(@Param("limit") int limit);

    @Modifying
    @Query("DELETE FROM NotificationQueue n WHERE n.createdAt < :cutoffTime")
    void deleteOldRecords(@Param("cutoffTime") LocalDateTime cutoffTime);

    @Modifying
    @Query("UPDATE NotificationQueue n SET n.status = 'PENDING' WHERE n.status = 'PROCESSING' AND n.updatedAt < :timeThreshold")
    int resetStuckProcessing(@Param("timeThreshold") LocalDateTime timeThreshold);
}