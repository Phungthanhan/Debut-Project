package org.example.goalinproject.repository;

import org.example.goalinproject.entity.UserTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserTagRepository extends JpaRepository<UserTag, Object> {
    boolean existsByUserIdAndTagId(Long userId, Long tagId);
    List<UserTag> findByUserIdIn(List<Long> userIds);
    @Modifying
    @Query("DELETE FROM UserTag u WHERE u.userId = :userId AND u.tagId IN :tagIds")
    void deleteByUserIdAndTagIdIn(@Param("userId") Long userId, @Param("tagIds") List<Long> tagIds);
}