package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateQuizCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AffiliateQuizCategoryRepository extends JpaRepository<AffiliateQuizCategory, Long> {
    // 🔥 THÊM DÒNG NÀY: Spring sẽ tự hiểu là "SELECT * FROM categories WHERE name = ?"
    Optional<AffiliateQuizCategory> findByName(String name);
}
