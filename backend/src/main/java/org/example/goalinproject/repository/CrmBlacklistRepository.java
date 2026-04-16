package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmBlacklist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CrmBlacklistRepository extends JpaRepository<CrmBlacklist, Long> {
    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM CrmBlacklist b WHERE b.emailOrPhone = :emailOrPhone")
    boolean existsByEmailOrPhone(@Param("emailOrPhone") String emailOrPhone);
}
