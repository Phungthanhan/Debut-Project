package org.example.goalinproject.repository;

import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscTargetType;
import org.example.goalinproject.disc.enums.DiscTestStatus;
import org.example.goalinproject.entity.DiscTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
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
}
