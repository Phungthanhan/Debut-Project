package org.example.goalinproject.repository;

import org.example.goalinproject.entity.NotificationTemplateConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NotificationTemplateConfigRepository extends JpaRepository<NotificationTemplateConfig, Long> {

    // Tìm cấu hình dựa trên mã type (VD: INVITATION, SYSTEM...)
    Optional<NotificationTemplateConfig> findByTypeCode(String typeCode);
}