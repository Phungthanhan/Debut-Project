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
    // 🔥 ĐÃ FIX: Dùng dấu phẩy (,) và WHERE thay vì JOIN ON
    @Query("SELECT t.tagKey FROM Tag t, BlueprintMatchingTag brt WHERE t.id = brt.tagId AND brt.blueprintId = :blueprintId")
    List<String> findRequiredTagKeysByBlueprintId(@Param("blueprintId") Long blueprintId);

    // Thêm vào TagRepository.java:
    boolean existsByTagKey(String tagKey);

    List<Tag> findByTagKeyIn(List<String> tagKeys);


}
