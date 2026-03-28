package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmLostReason;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CrmLostReasonRepository extends JpaRepository<CrmLostReason, Long> {
    // Nếu bảng có cột is_active thì có thể dùng hàm này:
    // List<CrmLostReason> findByIsActiveTrue();
    List<CrmLostReason> findByIsActiveTrue();
}
