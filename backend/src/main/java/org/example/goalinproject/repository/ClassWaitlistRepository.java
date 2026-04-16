package org.example.goalinproject.repository; // Điều chỉnh package

import org.example.goalinproject.entity.ClassWaitlist;
import org.example.goalinproject.class_service_management.enums.WaitlistStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassWaitlistRepository extends JpaRepository<ClassWaitlist, Long> {

    // 1. Dùng cho nhân viên: Lấy danh sách những người đang chờ của 1 lớp, ưu tiên người đến trước
    List<ClassWaitlist> findByClassIdAndStatusOrderByCreatedAtAsc(Long classId, WaitlistStatus status);

    // 2. Dùng để check spam: Xem học sinh này đã có trong hàng đợi (WAITING hoặc INVITED) của lớp này chưa
    Optional<ClassWaitlist> findByClassIdAndStudentIdAndStatusIn(Long classId, Long studentId, List<WaitlistStatus> statuses);
}