package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmPipeline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface CrmPipelineRepository extends JpaRepository<CrmPipeline, Long> {
    // 🌟 THÊM HÀM NÀY ĐỂ SẮP XẾP MỚI NHẤT LÊN ĐẦU
    List<CrmPipeline> findAllByOrderByIdDesc();

    // Lấy danh sách các Phễu đang hoạt động
    List<CrmPipeline> findByIsActiveTrue();

    boolean existsByNameIgnoreCase(String name);

    @Query("SELECT p FROM CrmPipeline p WHERE p.id IN :ids ORDER BY p.name ASC")
    List<CrmPipeline> findByIdsOrdered(@Param("ids") Set<Long> ids);
}