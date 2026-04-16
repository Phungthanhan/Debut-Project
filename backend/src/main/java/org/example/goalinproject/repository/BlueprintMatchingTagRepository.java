package org.example.goalinproject.repository;

import org.example.goalinproject.entity.BlueprintMatchingTag;
import org.example.goalinproject.entity.BlueprintMatchingTagId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlueprintMatchingTagRepository extends JpaRepository<BlueprintMatchingTag, BlueprintMatchingTagId> {
    @Query("SELECT b.tagId FROM BlueprintMatchingTag b WHERE b.blueprintId = :blueprintId")
    List<Long> findTagIdsByBlueprintId(@Param("blueprintId") Long blueprintId);

    void deleteByBlueprintId(Long blueprintId);

    List<BlueprintMatchingTag> findByBlueprintId(Long blueprintId);
}