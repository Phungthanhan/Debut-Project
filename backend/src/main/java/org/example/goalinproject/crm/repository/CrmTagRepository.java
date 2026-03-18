package org.example.goalinproject.crm.repository;

import org.example.goalinproject.entity.CrmTag;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CrmTagRepository extends JpaRepository<CrmTag, Long> {
    List<CrmTag> findByIsActiveTrue();

    // 🌟 THÊM HÀM NÀY ĐỂ CHECK XEM TAG ĐÃ TỒN TẠI CHƯA
    Optional<CrmTag> findByCode(String code);

    Optional<CrmTag> findByCodeIgnoreCase(String code);
}