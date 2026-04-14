package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AdminWalletLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdminWalletLogRepository extends JpaRepository<AdminWalletLog, Long> {
    List<AdminWalletLog> findAllByOrderByCreatedAtDesc();

    @Query("SELECT l FROM AdminWalletLog l WHERE " +
            "(CAST(:action AS string) IS NULL OR l.action = :action) AND " +
            "(CAST(:keyword AS string) IS NULL OR :keyword = '' OR " +
            "LOWER(l.adminName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(l.targetUserName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(l.targetBankInfo) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "CAST(l.withdrawalRequestId AS string) LIKE CONCAT('%', :keyword, '%'))")
    Page<AdminWalletLog> searchLogs(@Param("keyword") String keyword,
                                    @Param("action") String action,
                                    Pageable pageable);


}
