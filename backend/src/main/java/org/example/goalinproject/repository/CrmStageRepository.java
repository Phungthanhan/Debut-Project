package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface CrmStageRepository extends JpaRepository<CrmStage, Long> {

    // Lấy danh sách cột theo Phễu, sắp xếp thứ tự từ trái qua phải
    List<CrmStage> findByPipelineIdOrderByOrderIndexAsc(Long pipelineId);

    // Tìm thứ tự (order_index) lớn nhất hiện tại của một Phễu
    @Query("SELECT COALESCE(MAX(s.orderIndex), -1) FROM CrmStage s WHERE s.pipelineId = :pipelineId")
    Integer findMaxOrderIndexByPipelineId(@Param("pipelineId") Long pipelineId);

    // Tìm Cột đầu tiên của 1 Phễu (dựa vào orderIndex nhỏ nhất)
    Optional<CrmStage> findFirstByPipelineIdOrderByOrderIndexAsc(Long pipelineId);

    @Query("SELECT s.id FROM CrmStage s WHERE s.pipelineId = :pipelineId AND s.isWonStage = true")
    Optional<Long> findWonStageIdByPipeline(@Param("pipelineId") Long pipelineId);

    @Query("SELECT s.id FROM CrmStage s WHERE s.pipelineId = :pipelineId AND s.isLostStage = true")
    Optional<Long> findLostStageIdByPipeline(@Param("pipelineId") Long pipelineId);

    @Modifying
    @Transactional
        // Đảm bảo việc xóa diễn ra trong một transaction
    void deleteByPipelineId(Long pipelineId);

    // Kiểm tra xem Pipeline đã có cột WON/LOST nào chưa (dùng cho Create)
    boolean existsByPipelineIdAndIsWonStageTrue(Long pipelineId);
    boolean existsByPipelineIdAndIsLostStageTrue(Long pipelineId);

    // Kiểm tra xem Pipeline đã có cột WON/LOST nào khác với ID hiện tại chưa (dùng cho Update)
    boolean existsByPipelineIdAndIsWonStageTrueAndIdNot(Long pipelineId, Long id);
    boolean existsByPipelineIdAndIsLostStageTrueAndIdNot(Long pipelineId, Long id);

    boolean existsByPipelineIdAndOrderIndex(Long pipelineId, Integer orderIndex);
    boolean existsByPipelineIdAndOrderIndexAndIdNot(Long pipelineId, Integer orderIndex, Long id);

}
