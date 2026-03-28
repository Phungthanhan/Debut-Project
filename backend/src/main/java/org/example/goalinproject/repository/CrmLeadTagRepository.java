package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmLeadTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CrmLeadTagRepository extends JpaRepository<CrmLeadTag, CrmLeadTag.CrmLeadTagId> {
    @Modifying
    @Query("DELETE FROM CrmLeadTag clt WHERE clt.leadId = :leadId AND clt.tagId = :tagId")
    void deleteByLeadIdAndTagId(Long leadId, Long tagId);
}
