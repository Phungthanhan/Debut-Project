package org.example.goalinproject.repository;

import org.example.goalinproject.entity.FeedbackForm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FeedbackFormRepository extends JpaRepository<FeedbackForm, Long> {
    @Query("SELECT f FROM FeedbackForm f WHERE " +
            "(:search = '' OR LOWER(f.code) LIKE :search OR LOWER(f.name) LIKE :search) AND " +
            "(:isActive IS NULL OR f.isActive = :isActive) AND " +
            "(:appliesTo = '' OR CAST(f.appliesTo AS string) = :appliesTo)")
    Page<FeedbackForm> findWithFilters(
            @Param("search") String search,
            @Param("isActive") Boolean isActive,
            @Param("appliesTo") String appliesTo,
            Pageable pageable
    );
    boolean existsByCode(String code);
}
