package org.example.goalinproject.repository;

import org.example.goalinproject.entity.DiscOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiscOptionRepository extends JpaRepository<DiscOption, Long> {
    List<DiscOption> findAllByQuestionId(Long questionId);
}
