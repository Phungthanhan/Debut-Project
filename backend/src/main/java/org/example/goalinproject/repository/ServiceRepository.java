package org.example.goalinproject.repository;
import org.example.goalinproject.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ServiceRepository extends JpaRepository<ServiceEntity, Long> {
    List<ServiceEntity> findByIsActiveTrueAndIsPublicTrue(); // Lấy gói đang bán
    boolean existsByCode(String code);
}