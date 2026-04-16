package org.example.goalinproject.repository;

import org.example.goalinproject.entity.SessionBlueprint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SessionBlueprintRepository extends JpaRepository<SessionBlueprint, Long> {
    List<SessionBlueprint> findByIsActiveTrue();
}
