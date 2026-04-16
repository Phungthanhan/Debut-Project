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
    List<ServiceEntity> findByIsActiveTrue();

    @Query("SELECT s FROM ServiceEntity s WHERE " +
            "(:classTypeId IS NULL OR s.classTypeId = :classTypeId) AND " +
            "(:#{#search == null ? 1 : 0} = 1 OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(s.code) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
            "(:#{#minPrice == null ? 1 : 0} = 1 OR s.defaultPrice >= :minPrice) AND " +
            "(:#{#maxPrice == null ? 1 : 0} = 1 OR s.defaultPrice <= :maxPrice) AND " +
            "(:#{#minSize == null ? 1 : 0} = 1 OR s.targetStudentCount >= :minSize) AND " +
            "(:#{#maxSize == null ? 1 : 0} = 1 OR s.targetStudentCount <= :maxSize) " )
    Page<ServiceEntity> searchServices(
            @Param("classTypeId") Long classTypeId,
            @Param("search") String search,
            @Param("minPrice") java.math.BigDecimal minPrice,
            @Param("maxPrice") java.math.BigDecimal maxPrice,
            @Param("minSize") Integer minSize,
            @Param("maxSize") Integer maxSize,
            Pageable pageable
    );

    boolean existsByCode(String code);
}
