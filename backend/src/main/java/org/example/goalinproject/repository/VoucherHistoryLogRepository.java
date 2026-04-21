// backend/src/main/java/org/example/goalinproject/repository/VoucherHistoryLogRepository.java
package org.example.goalinproject.repository;

import org.example.goalinproject.entity.VoucherHistoryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoucherHistoryLogRepository extends JpaRepository<VoucherHistoryLog, Long> {
    // Thêm hàm lấy lịch sử theo issuanceId để sau này Frontend/Admin hiển thị
    List<VoucherHistoryLog> findByVoucherIssuanceIdOrderByCreatedAtDesc(Long issuanceId);
}