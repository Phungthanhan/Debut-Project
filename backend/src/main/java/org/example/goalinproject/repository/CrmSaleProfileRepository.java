package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmSaleProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CrmSaleProfileRepository extends JpaRepository<CrmSaleProfile, Long> {
    // 1. Tìm hồ sơ Sale theo ID của User
    Optional<CrmSaleProfile> findByUserId(Long userId);

    // 2. Lấy danh sách Sale đủ điều kiện nhận Lead tự động (Round-Robin)
    // Điều kiện: Đang bật nhận số (isAutoReceive = true) VÀ chưa đầy sức chứa
    // Sắp xếp: Ưu tiên người lâu nhất chưa được chia số (lastAssignedAt ASC, đẩy NULL lên đầu)
    @Query("SELECT p FROM CrmSaleProfile p " +
            "WHERE p.isAutoReceive = true " +
            "AND p.currentLeadsCount < p.maxLeadsCapacity " +
            "ORDER BY p.lastAssignedAt ASC NULLS FIRST")
    List<CrmSaleProfile> findEligibleSalesForAutoDistribution();

    // Thêm hàm này để Manager Tắt/Bật nhận khách hàng loạt chỉ với 1 câu query
    @Modifying
    @Query("UPDATE CrmSaleProfile p SET p.isAutoReceive = :status")
    void updateAllAutoReceiveStatus(@Param("status") Boolean status);

    Boolean existsByUserId(Long userId);
    // Thêm hàm này để xử lý Atomic thay vì gọi Get rồi Set
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE CrmSaleProfile p SET p.currentLeadsCount = p.currentLeadsCount + :amount " +
            "WHERE p.userId = :profileId AND (p.currentLeadsCount + :amount) >= 0 " +
            "AND (p.currentLeadsCount + :amount) <= p.maxLeadsCapacity")
    int updateCapacityAtomic(@Param("profileId") Long profileId, @Param("amount") int amount);
}