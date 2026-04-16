package org.example.goalinproject.repository;

import org.example.goalinproject.customer_relationship_management.enums.TaskStatus;
import org.example.goalinproject.entity.CrmTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CrmTaskRepository extends JpaRepository<CrmTask, Long> {

    // 1. Lọc danh sách Task của 1 Sale (Hỗ trợ lọc theo trạng thái và ngày)
    @Query("SELECT t FROM CrmTask t WHERE t.assigneeId = :assigneeId " +
            "AND (CAST(:status AS string) IS NULL OR t.status = :status) " +
            "AND (CAST(:fromDate AS timestamp) IS NULL OR t.dueDate >= :fromDate) " +
            "AND (CAST(:toDate AS timestamp) IS NULL OR t.dueDate <= :toDate) " +
            "ORDER BY t.dueDate ASC")
    Page<CrmTask> searchTasks(
            @Param("assigneeId") Long assigneeId,
            @Param("status") TaskStatus status,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable);
    // 2. Đếm số lượng việc bị quá hạn (Badge đỏ trên Menu)
    @Query("SELECT COUNT(t) FROM CrmTask t WHERE t.assigneeId = :assigneeId " +
            "AND t.status NOT IN :excludedStatuses " +
            "AND t.dueDate < :now")
    long countOverdueTasks(
            @Param("assigneeId") Long assigneeId,
            @Param("excludedStatuses") List<TaskStatus> excludedStatuses,
            @Param("now") LocalDateTime now);

    List<CrmTask> findByLeadIdOrderByDueDateDesc(Long leadId);
}