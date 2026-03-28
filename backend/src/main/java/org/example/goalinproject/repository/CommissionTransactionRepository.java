package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CommissionTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface CommissionTransactionRepository extends JpaRepository<CommissionTransaction, Long> {

    // API 4.4: Lấy danh sách hoa hồng của 1 CTV cụ thể (Sắp xếp mới nhất lên đầu)
    List<CommissionTransaction> findByBeneficiaryUserIdOrderByCreatedAtDesc(Long userId);

    // API 4.5: Lấy toàn bộ sổ cái cho Admin (Dùng sẵn hàm findAll(Pageable) của JpaRepository)

    // Tính tổng tiền hoa hồng theo trạng thái (Dùng để tính PENDING_COMMISSION)
    @Query("SELECT COALESCE(SUM(t.netAmount), 0) FROM CommissionTransaction t WHERE t.beneficiaryUserId = :userId AND t.status = :status")
    BigDecimal sumNetAmountByBeneficiaryUserIdAndStatus(@Param("userId") Long userId, @org.springframework.data.repository.query.Param("status") String status);

    // Đếm số lượng giao dịch phát sinh hoa hồng trực tiếp (F1) để tính tỷ lệ chuyển đổi
    @Query("SELECT COUNT(t) FROM CommissionTransaction t WHERE t.beneficiaryUserId = :userId AND t.levelFromBuyer = 1")
    Long countDirectTransactionsByUserId(@Param("userId") Long userId);

    // 1. Tính tổng doanh thu toàn đội (Dựa trên Gross Amount của tất cả đơn hàng)
    // LƯU Ý: Nếu Manager chỉ quản lý 1 nhóm, bạn cần truyền thêm Lineage Path vào điều kiện WHERE
    @Query("SELECT COALESCE(SUM(t.grossAmount), 0) FROM CommissionTransaction t")
    BigDecimal sumTotalTeamRevenue();

    // 2. Tìm Top xuất sắc nhất
    @Query("SELECT t.beneficiaryUserId as userId, SUM(t.grossAmount) as totalRevenue " +
            "FROM CommissionTransaction t GROUP BY t.beneficiaryUserId ORDER BY totalRevenue DESC")
    Page<TopPerformerProjection> findTopPerformers(Pageable pageable);

    // Dùng Interface Projection để hứng dữ liệu Group By
    interface TopPerformerProjection {
        Long getUserId();
        BigDecimal getTotalRevenue();
    }

    List<CommissionTransaction> findByOrderId(Long orderId);
}
