package org.example.goalinproject.repository;

import org.example.goalinproject.entity.HollandQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HollandQuestionRepository extends JpaRepository<HollandQuestion, Long> {
    // Hiện tại chỉ cần các hàm mặc định của JpaRepository (save, findById, findAll...)
    List<HollandQuestion> findAllByOrderByIdAsc();

    // Thêm hàm này vào HollandQuestionRepository
    List<HollandQuestion> findByIsActiveTrueOrderByIdAsc();
}
