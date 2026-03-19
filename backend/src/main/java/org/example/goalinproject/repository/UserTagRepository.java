package org.example.goalinproject.repository;

import org.example.goalinproject.entity.UserTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserTagRepository extends JpaRepository<UserTag, Object> {
    boolean existsByUserIdAndTagId(Long userId, Long tagId);
}