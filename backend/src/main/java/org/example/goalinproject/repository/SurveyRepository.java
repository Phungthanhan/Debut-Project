package org.example.goalinproject.repository;

import org.example.goalinproject.entity.Survey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SurveyRepository extends JpaRepository<Survey, Long> {
    // Chúng ta sẽ thêm các hàm tìm kiếm sau, tạm thời kế thừa JpaRepository là đủ.
}
