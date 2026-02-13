package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ServiceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceEntityRepository extends JpaRepository<ServiceEntity,Long> {
    Page<ServiceEntity> findByNameContainingOrCodeContaining(String search, String s, PageRequest pageable);

}
