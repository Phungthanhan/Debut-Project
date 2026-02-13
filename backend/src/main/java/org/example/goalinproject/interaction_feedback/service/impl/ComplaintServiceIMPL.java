package org.example.goalinproject.interaction_feedback.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.security.SecurityUtils;
import org.example.goalinproject.entity.Complaint;
import org.example.goalinproject.entity.StudentProfiles;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.interaction_feedback.dto.request.ComplaintRequest;
import org.example.goalinproject.interaction_feedback.enums.RequestStatus;
import org.example.goalinproject.interaction_feedback.service.ComplaintService;
import org.example.goalinproject.repository.ComplaintRepository;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplaintServiceIMPL implements ComplaintService {
    private final ComplaintRepository complaintRepository;
    private final StudentProfileRepository studentRepository;
    private final UserRepository userRepository;

    // Hàm helper để lấy thông tin Student hiện tại
    private StudentProfiles getCurrentStudent() {
        // 1. Lấy email từ Security Context (Token)
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        // 2. Tìm User gốc từ Email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy User với email: " + email));

        // 3. Tìm Student Profile từ User ID
        return studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Bạn chưa cập nhật hồ sơ học viên. Vui lòng cập nhật Profile trước khi gửi khiếu nại!"));
    }

    @Override
    @Transactional
    public Complaint create(ComplaintRequest req) {
        StudentProfiles student = getCurrentStudent();

        Complaint complaint = new Complaint();
        complaint.setStudentId(student.getId());
        complaint.setTitle(req.getTitle());
        complaint.setDescription(req.getDescription());

        // 🔹 Dùng Enum RequestStatus
        complaint.setStatus(RequestStatus.SUBMITTED);

        complaint.setCreatedAt(LocalDateTime.now());
        complaint.setUpdatedAt(LocalDateTime.now());

        return complaintRepository.save(complaint);
    }

    @Override
    public List<Complaint> getMyFeedbacks() {
        StudentProfiles student = getCurrentStudent();
        return complaintRepository.findByStudentIdOrderByCreatedAtDesc(student.getId());
    }

    @Override
    public Complaint getDetail(Long id) {
        return complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khiếu nại/góp ý này"));
    }
}
