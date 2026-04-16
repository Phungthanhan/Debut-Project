package org.example.goalinproject.repository;

import org.example.goalinproject.entity.DiscAnswer;
import org.example.goalinproject.entity.DiscQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiscAnswerRepository extends JpaRepository<DiscAnswer, Long> {

    List<DiscAnswer> findAllByDiscTestAttemptId(Long discTestAttemptId);
}
