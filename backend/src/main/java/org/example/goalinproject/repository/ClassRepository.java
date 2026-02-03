package org.example.goalinproject.repository;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.entity.ClassEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ClassRepository extends JpaRepository<ClassEntity, Long> {
    // API 034: Tìm lớp theo Gói và Thời gian
    @Query("SELECT c FROM ClassEntity c JOIN c.service s " +
            "WHERE s.id = :packageId " +
            "AND c.status = 'OPEN' " + // Chỉ lấy lớp đang mở
            "AND c.createdAt BETWEEN :fromDate AND :toDate")
    List<ClassEntity> findClassesByPackage(Long packageId, LocalDateTime fromDate, LocalDateTime toDate);

    // Tìm lớp public sắp diễn ra
    Page<ClassEntity> findByStatus(ClassStatus status, Pageable pageable);
}