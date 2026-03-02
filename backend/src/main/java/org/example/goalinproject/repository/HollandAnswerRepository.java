package org.example.goalinproject.repository;

import org.example.goalinproject.entity.HollandAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HollandAnswerRepository extends JpaRepository<HollandAnswer, Long> {
}
