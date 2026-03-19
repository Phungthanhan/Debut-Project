package org.example.goalinproject.repository;

import org.example.goalinproject.entity.BlueprintRequiredTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BlueprintRequiredTagRepository extends JpaRepository<BlueprintRequiredTag, Long> {
}