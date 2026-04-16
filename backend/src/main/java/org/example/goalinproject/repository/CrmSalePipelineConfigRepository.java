package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmSalePipelineConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface CrmSalePipelineConfigRepository extends JpaRepository<CrmSalePipelineConfig, Long> {
    List<CrmSalePipelineConfig> findByUserId(Long userId);
    List<CrmSalePipelineConfig> findByPipelineId(Long pipelineId);
    Optional<CrmSalePipelineConfig> findByUserIdAndPipelineId(Long userId, Long pipelineId);

    // Xóa những cấu hình cũ nếu Sếp gỡ luồng của Sale
    void deleteByUserIdAndPipelineIdNotIn(Long userId, Set<Long> pipelineIds);
}
