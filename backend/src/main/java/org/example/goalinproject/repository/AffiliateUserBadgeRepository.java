package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateUserBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface AffiliateUserBadgeRepository extends JpaRepository<AffiliateUserBadge, Long> {
    // Tìm danh sách huy hiệu của 1 user, sắp xếp ngày nhận mới nhất lên đầu
    List<AffiliateUserBadge> findByUserIdOrderByEarnedAtDesc(Long userId);

    // Kiểm tra xem user này đã có huy hiệu này chưa (Chống trao trùng 2 lần)
    boolean existsByUserIdAndBadgeId(Long userId, Integer badgeId);

    // Thêm hàm xóa theo badgeId, Spring Data JPA sẽ tự dịch ra câu lệnh DELETE SQL cực nhanh
    @Transactional
    void deleteByBadgeId(Integer badgeId);
}