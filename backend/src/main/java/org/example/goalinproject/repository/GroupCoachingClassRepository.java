package org.example.goalinproject.repository;

import org.example.goalinproject.entity.GroupCoachingClass;
import org.example.goalinproject.entity.GroupCoachingRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface GroupCoachingClassRepository extends JpaRepository<GroupCoachingClass, Long> {
    // Tìm các lớp đang ở trạng thái lên kế hoạch
    List<GroupCoachingClass> findByStatus(String status);

    // Tìm lớp của Coach theo danh sách trạng thái
    List<GroupCoachingClass> findByMentorIdAndStatusInOrderByUpdatedAtDesc(
            Long mentorId,
            Collection<String> statuses
    );
}