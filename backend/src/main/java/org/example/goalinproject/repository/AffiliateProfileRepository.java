package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateProfile;
import org.example.goalinproject.lms.dto.response.AffiliateDropdownResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface AffiliateProfileRepository extends JpaRepository<AffiliateProfile, Long> {
    // 🔥 Tìm TẤT CẢ tuyến dưới dựa vào chuỗi phả hệ (Bắt đầu bằng Lineage Path của tuyến trên)
    List<AffiliateProfile> findByLineagePathStartingWith(String prefix);

    // 🔥 Lấy danh sách cho Admin có lọc theo kycStatus (Nếu truyền null thì lấy hết)
    @Query("SELECT a FROM AffiliateProfile a WHERE (:status IS NULL OR a.kycStatus = :status)")
    Page<AffiliateProfile> findAllWithFilter(@Param("status") String status, Pageable pageable);

    AffiliateProfile findByUserId(Long userId);
    long countByLearningPathIdIsNotNull();

    // 🔥 Thêm hàm đếm tổng số nhân viên đã hoàn thành (tốt nghiệp) lộ trình
    long countByIsCompletedIntroTrue();

    // 🔥 QUAN TRỌNG NHẤT (Tìm người trễ Deadline):
// Hạn chót < thời gian hiện tại VÀ trạng thái hoàn thành là FALSE
    long countByPathDeadlineAtBeforeAndIsCompletedIntroFalse(java.time.LocalDateTime currentTime);

    List<AffiliateProfile> findByUserIdIn(Collection<Long> userIds);
    List<AffiliateProfile> findByLearningPathId(Long learningPathId);

    @Query("SELECT new org.example.goalinproject.lms.dto.response.AffiliateDropdownResponse(u.id, u.email, p.fullName) " +
            "FROM User u INNER JOIN AffiliateProfile p ON u.id = p.userId")
    List<AffiliateDropdownResponse> getAffiliatesForDropdown();
}
