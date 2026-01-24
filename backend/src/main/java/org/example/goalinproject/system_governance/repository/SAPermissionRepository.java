package org.example.goalinproject.system_governance.repository;


import org.example.goalinproject.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SAPermissionRepository extends JpaRepository<Permission, Long> {
    // Lấy tất cả permission để hiển thị bảng chọn quyền [cite: 360]
    List<Permission> findAll();
}
