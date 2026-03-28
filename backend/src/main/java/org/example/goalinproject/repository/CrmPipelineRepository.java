package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmPipeline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CrmPipelineRepository extends JpaRepository<CrmPipeline, Long> {

    // Lấy danh sách các Phễu đang hoạt động
    List<CrmPipeline> findByIsActiveTrue();

    boolean existsByNameIgnoreCase(String name);
}