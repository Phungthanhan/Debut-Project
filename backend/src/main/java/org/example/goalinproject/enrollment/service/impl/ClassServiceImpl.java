package org.example.goalinproject.enrollment.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.enrollment.dto.response.JoinInfoResponse;
import org.example.goalinproject.enrollment.enums.CheckInMethod;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.enrollment.repository.*;
import org.example.goalinproject.repository.ClassRepository;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.example.goalinproject.repository.StudentScheduleAttendanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassServiceImpl {

    private final ClassRepository classRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final EnrollmentClassParticipationRepository participationRepo;

    // Repo mới thêm
    private final EnrollmentScheduleRepository scheduleRepository;
    private final StudentScheduleAttendanceRepository attendanceRepository;

    @Transactional
    public JoinInfoResponse joinClass(Long classId, User currentUser) {
        // 1. Validate User
        if (currentUser == null) throw new RuntimeException("Bạn cần đăng nhập.");

        StudentProfiles student = studentProfileRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ học viên."));
        Long studentId = student.getId();

        // 2. Validate Quyền
        boolean canJoin = participationRepo.existsByClassIdAndStudentIdAndStatusIn(
                classId, studentId,
                List.of(ParticipationStatus.REGISTERED, ParticipationStatus.STUDYING)
        );
        if (!canJoin) throw new RuntimeException("Bạn chưa đăng ký lớp học này.");

        // 3. Tìm buổi học
        LocalDateTime now = LocalDateTime.now();
        var sessionOpt = scheduleRepository.findRelevantSession(classId, now);
        ClassEntity clazz = classRepository.findById(classId).orElseThrow();

        // --- 🔥 STUB DỮ LIỆU (NẾU DB TRỐNG HOẶC CHƯA CÓ LỊCH) ---
        String meetingUrl = "https://meet.google.com/stub-data-link-test"; // Link mặc định giả lập
        String sessionTitle = "Buổi học thử nghiệm (Stub Data)";
        Long sessionIdForAttendance = null;
        LocalDateTime startTime = now.minusMinutes(5); // Giả lập buổi học đã bắt đầu 5p trước
        LocalDateTime endTime = now.plusHours(2);      // Giả lập buổi học kết thúc sau 2h

        // Nếu DB có dữ liệu thật thì dùng dữ liệu thật
        if (sessionOpt.isPresent()) {
            ClassSchedule session = sessionOpt.get();
            if (session.getMeetingUrl() != null && !session.getMeetingUrl().isEmpty()) {
                meetingUrl = session.getMeetingUrl();
            }
            sessionTitle = "Buổi học: " + session.getStartTime();
            sessionIdForAttendance = session.getId();
            startTime = session.getStartTime();
            endTime = session.getEndTime();
        } else {
            // Nếu không tìm thấy buổi nào trong DB (lớp chưa xếp lịch),
            // Ta dùng sessionId = -1 hoặc logic nào đó để test,
            // nhưng tốt nhất là in log cảnh báo.
            System.out.println("⚠️ CẢNH BÁO: Không tìm thấy lịch học thật, sử dụng Stub Data!");
        }

        // 4. LOGIC ĐIỂM DANH (ATTENDANCE)
        // Cho phép vào lớp trước 15p và trong suốt buổi học
        LocalDateTime entryAllowedTime = startTime.minusMinutes(15);

        if (now.isAfter(entryAllowedTime) && now.isBefore(endTime)) {
            // Chỉ điểm danh nếu có ID buổi học thật (tránh lưu rác khi stub)
            if (sessionIdForAttendance != null) {
                // Check duplicate
                if (attendanceRepository.findByStudentIdAndScheduleId(studentId, sessionIdForAttendance).isEmpty()) {
                    StudentScheduleAttendance attendance = StudentScheduleAttendance.builder()
                            .studentId(studentId)
                            .scheduleId(sessionIdForAttendance)
                            .isCheckedIn(true)
                            .checkInTime(now)
                            .checkInMethod(CheckInMethod.LINK_CLICK)
                            .note("Checked in via Web Portal")
                            .build();
                    attendanceRepository.save(attendance);
                    System.out.println("✅ ĐIỂM DANH THÀNH CÔNG: SV " + studentId + " - Session " + sessionIdForAttendance);
                }
            }
        } else {
            // Nếu click vào ngoài giờ học (ví dụ quá sớm hoặc quá muộn),
            // tùy logic có thể chặn hoặc vẫn cho vào xem record.
            // Ở đây ta vẫn trả link để test cho dễ.
            sessionTitle += " (Ngoài giờ học)";
        }

        return JoinInfoResponse.builder()
                .classId(clazz.getId())
                .classTitle(clazz.getTitle())
                .status("studying")
                .joinInfo(JoinInfoResponse.JoinInfoDetail.builder()
                        .platform("Google Meet")
                        .meetingUrl(meetingUrl) // Trả về link (thật hoặc stub)
                        .sessionTitle(sessionTitle)
                        .build())
                .build();
    }
}