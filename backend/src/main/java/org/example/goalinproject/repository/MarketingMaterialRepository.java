package org.example.goalinproject.repository;

import org.example.goalinproject.entity.MarketingMaterial;
import org.example.goalinproject.mkt_materials.enums.MaterialStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MarketingMaterialRepository extends JpaRepository<MarketingMaterial, Long> {

    // Hàm này cho CTV lấy danh sách (Chỉ lấy cái ACTIVE)
    Page<MarketingMaterial> findByStatusOrderByCreatedAtDesc(MaterialStatus status, Pageable pageable);

    // Hàm này cho Admin search (Có thể truyền status hoặc không)
    Page<MarketingMaterial> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}