package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmSaleProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CrmSaleProfileRepository extends JpaRepository<CrmSaleProfile, Long> {
}