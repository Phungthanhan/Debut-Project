package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ServiceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceEntityRepository extends JpaRepository<ServiceEntity,Long> {
    Page<ServiceEntity> findByNameContainingOrCodeContaining(String search, String s, PageRequest pageable);
    List<ServiceEntity> findByIsActiveTrue();

    @Query("SELECT s FROM ServiceEntity s JOIN ClassType ct on s.classTypeId = ct.id " +
            "WHERE ct.code = 'GROUP_COACHING' AND s.isActive = true AND s.isPublic = true")
    List<ServiceEntity> findAllActiveGroupCoachingServices();

}
