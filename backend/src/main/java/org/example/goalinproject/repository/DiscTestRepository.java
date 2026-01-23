package org.example.goalinproject.repository;

import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscTargetType;
import org.example.goalinproject.disc.enums.DiscTestStatus;
import org.example.goalinproject.entity.DiscTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiscTestRepository extends JpaRepository<DiscTest, Long>, JpaSpecificationExecutor<DiscTest> {
    boolean existsByCode(String code);

    List<DiscTest> findAllByTargetTypeAndAccessLevelAndStatusAndIdNot(
            DiscTargetType targetType,
            AccessLevel accessLevel,
            DiscTestStatus status,
            Long excludeId
    );

    @Query("SELECT t FROM DiscTest t WHERE " +
            "(:keyword IS NULL OR t.title ILIKE %:keyword% OR t.code ILIKE %:keyword%) " +
            "AND (:accessLevel IS NULL OR t.accessLevel = :accessLevel) " +
            "AND (:status IS NULL OR t.status = :status)")
    Page<DiscTest> searchTemplates(
            @Param("keyword") String keyword,
            @Param("accessLevel") AccessLevel accessLevel,
            @Param("status") DiscTestStatus status,
            Pageable pageable
    );
}
