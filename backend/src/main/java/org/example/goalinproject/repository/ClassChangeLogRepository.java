package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ClassChangeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClassChangeLogRepository extends JpaRepository<ClassChangeLog, Long> {
    // Lấy log của 1 lớp, sắp xếp mới nhất lên đầu
    List<ClassChangeLog> findByClassIdOrderByTimestampDesc(Long classId);

    // 🔥 THÊM HÀM NÀY: Xóa log theo Class ID
    @Modifying
    @Query("DELETE FROM ClassChangeLog l WHERE l.classId = :classId")
    void deleteByClassId(@Param("classId") Long classId);
}