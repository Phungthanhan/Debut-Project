package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ClassParticipation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ClassParticipationRepository extends JpaRepository<ClassParticipation, Long> {
}