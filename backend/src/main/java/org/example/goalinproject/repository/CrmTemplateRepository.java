package org.example.goalinproject.repository;
import org.example.goalinproject.customer_relationship_management.enums.TemplateType;
import org.example.goalinproject.entity.CrmTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CrmTemplateRepository extends JpaRepository<CrmTemplate, Long>{
    List<CrmTemplate> findByType(TemplateType type);
    // 🌟 THÊM DÒNG NÀY ĐỂ FIX LỖI: Tìm kiếm template theo ID của Brevo
    Optional<CrmTemplate> findByProviderTemplateId(String providerTemplateId);
    // Lọc template theo kênh (EMAIL, ZALO)
    List<CrmTemplate> findByChannel(String channel);

    // Tìm mẫu Zalo dựa trên ID của Zalo để lúc Sync không bị đúp (Duplicate)
    Optional<CrmTemplate> findByProviderTemplateIdAndChannel(String providerTemplateId, String channel);
}
