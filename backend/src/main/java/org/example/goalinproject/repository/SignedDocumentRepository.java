package org.example.goalinproject.repository;

import org.example.goalinproject.entity.SignedDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SignedDocumentRepository extends JpaRepository<SignedDocument, Long> {
    Optional<SignedDocument> findByUserIdAndTemplate_CodeAndStatus(Long userId, String templateCode, String status);
    // Thêm hàm tìm hợp đồng đang chờ ký của 1 user
    Optional<SignedDocument> findFirstByUserIdAndStatus(Long userId, String status);
    boolean existsByUserIdAndTemplate_CodeAndStatus(Long userId, String templateCode, String status);

    List<SignedDocument> findAllByUserIdAndStatus(Long userId, String status);
}