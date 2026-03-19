package org.example.goalinproject.repository;

import org.example.goalinproject.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
    Optional<Tag> findByTagKey(String tagKey);

    @Query("SELECT t.tagKey FROM Tag t JOIN UserTag ut ON t.id = ut.tagId WHERE ut.userId = :userId")
    List<String> findTagKeysByUserId(@Param("userId") Long userId);

    // Thêm vào file TagRepository.java đã có:
    @Query("SELECT t.tagKey FROM Tag t JOIN BlueprintRequiredTag brt ON t.id = brt.tagId WHERE brt.blueprintId = :blueprintId")
    List<String> findRequiredTagKeysByBlueprintId(@Param("blueprintId") Long blueprintId);

    // Thêm vào TagRepository.java:
    boolean existsByTagKey(String tagKey);

    List<Tag> findByTagKeyIn(List<String> tagKeys);
}
