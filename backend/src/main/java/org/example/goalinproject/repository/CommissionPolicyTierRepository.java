package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CommissionPolicyTier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CommissionPolicyTierRepository extends JpaRepository<CommissionPolicyTier, Long> {
    // Lấy cấu hình % theo từng tầng, xếp theo thứ tự F1, F2, F3...
    List<CommissionPolicyTier> findByPolicyIdOrderByLevelDepthAsc(Long policyId);
}
