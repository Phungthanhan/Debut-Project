package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AssessmentMatrixMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AssessmentMatrixMappingRepository extends JpaRepository<AssessmentMatrixMapping, Long> {
    // Để dùng cho API GET sau này, bạn có thể định nghĩa thêm các hàm tìm kiếm ở đây.
}
