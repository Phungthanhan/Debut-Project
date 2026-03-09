package org.example.goalinproject.repository;

import org.example.goalinproject.entity.StudentClassNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentClassNoteRepository extends JpaRepository<StudentClassNote, Long> {

    /**
     * Lấy danh sách ghi chú của 1 học viên.
     * Logic: Lấy (Note công khai) HOẶC (Note riêng tư do chính tôi viết).
     */
    @Query("SELECT n FROM StudentClassNote n " +
            "WHERE n.studentId = :studentId " +
            "AND (n.isPrivate = false OR n.authorId = :currentUserId) " +
            "ORDER BY n.createdAt DESC")
    List<StudentClassNote> findVisibleNotes(
            @Param("studentId") Long studentId,
            @Param("currentUserId") Long currentUserId
    );

    List<StudentClassNote> findTop3ByStudentIdAndAuthorIdOrderByCreatedAtDesc(Long studentId, Long authorId);
}
