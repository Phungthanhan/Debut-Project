package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ServiceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceEntityRepository extends JpaRepository<ServiceEntity,Long> {
    Page<ServiceEntity> findByNameContainingOrCodeContaining(String search, String s, PageRequest pageable);
    List<ServiceEntity> findByIsActiveTrue();

    // 🌟 SỬA CÂU QUERY THÀNH NHƯ SAU: Dùng COALESCE để tránh lỗi NULL của Database
    @Query("SELECT s FROM ServiceEntity s WHERE s.classTypeId = :classTypeId AND " +
            "(LOWER(s.name) LIKE LOWER(CONCAT('%', COALESCE(:search, ''), '%')) " +
            "OR LOWER(s.code) LIKE LOWER(CONCAT('%', COALESCE(:search, ''), '%')))")
    Page<ServiceEntity> findByClassTypeIdAndSearch(
            @Param("classTypeId") Long classTypeId,
            @Param("search") String search,
            org.springframework.data.domain.Pageable pageable
    );
}
