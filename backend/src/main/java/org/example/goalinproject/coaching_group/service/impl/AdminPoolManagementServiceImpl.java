package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.request.MoveStudentRequest;
import org.example.goalinproject.coaching_group.dto.response.PoolHeatmapResponse;
import org.example.goalinproject.coaching_group.dto.response.StudentInClassResponse;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.coaching_group.service.AdminPoolManagementService;
import org.example.goalinproject.entity.ClassBooking;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.ClassParticipation;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.entity.StudentProfiles;
import org.example.goalinproject.repository.ClassBookingRepository;
import org.example.goalinproject.repository.ClassParticipationRepository;
import org.example.goalinproject.repository.ClassRepository;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminPoolManagementServiceImpl implements AdminPoolManagementService {

    private final ClassBookingRepository classBookingRepository;
    private final ClassRepository classRepository;

    // TIÊM THÊM REPO ĐỂ XỬ LÝ CHO VÀO LỚP LUÔN (Nếu học sinh đã thanh toán cả gói)
    private final ClassParticipationRepository classParticipationRepository;
    private final StudentProfileRepository studentProfileRepository;

    @Override
    public List<PoolHeatmapResponse> getPoolHeatmap() {
        log.info("Admin is fetching Pool Heatmap data...");

        // LƯU Ý CHO BÁC: Trong câu SQL Native của hàm getPoolHeatmapData() dưới Repo,
        // bác nhớ group thêm theo `pathway_id` và `target_session_index` nữa nhé.
        // Tránh tình trạng học sinh đợi Buổi 1 và Buổi 2 bị cộng dồn chung vào 1 biểu đồ.
        List<Object[]> results = classBookingRepository.getPoolHeatmapData();

        return results.stream().map(row -> {
            String dayOfWeek = row[0].toString(); // VD: SATURDAY
            String rawTimeSlot = row[1].toString();  // VD: 19:00-21:00
            String tagKey = row[2].toString();    // VD: INTEREST_TECH
            Long count = (Long) row[3];           // Số người đang chờ

            String formattedTimeSlot = formatTimeSlotDisplay(dayOfWeek, rawTimeSlot);

            return PoolHeatmapResponse.builder()
                    .timeSlot(formattedTimeSlot)
                    .tagKey(tagKey)
                    .waitingCount(count)
                    .build();
        }).collect(Collectors.toList());
    }

    private String formatTimeSlotDisplay(String dayOfWeek, String timeSlot) {
        try {
            String shortDay = dayOfWeek.length() >= 3 ? dayOfWeek.substring(0, 3).toUpperCase() : dayOfWeek;
            String shortTime = timeSlot.replace(":00", "").replace("-", "_").trim();
            return shortDay + "_" + shortTime;
        } catch (Exception e) {
            return dayOfWeek + "_" + timeSlot;
        }
    }

    @Override
    @Transactional
    public Boolean moveStudent(MoveStudentRequest request) {
        log.info("Admin/CSKH is moving user {} from pool {} to class {}. Note: {}",
                request.getUserId(), request.getFromPoolId(), request.getToClassId(), request.getNote());

        // 1. Tìm bản ghi Đặt chỗ (Bể chờ) của học sinh
        ClassBooking booking = classBookingRepository.findById(request.getFromPoolId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin Bể chờ (Pool ID) này."));

        if (!booking.getStudentId().equals(request.getUserId())) {
            throw new RuntimeException("Dữ liệu không khớp: Bể chờ này không thuộc về User truyền vào.");
        }

        // Cập nhật: Cho phép lôi học sinh từ cả WAITING và PROPOSED_MATCH (Lỡ AI xếp sai, Admin tự bốc ra xếp lại)
        if (booking.getStatus() != BookingStatus.WAITING && booking.getStatus() != BookingStatus.PROPOSED_MATCH) {
            throw new RuntimeException("Chỉ có thể xếp lớp cho học sinh đang ở trạng thái WAITING hoặc PROPOSED_MATCH.");
        }

        // 2. Tìm lớp đích
        ClassEntity targetClass = classRepository.findById(request.getToClassId())
                .orElseThrow(() -> new RuntimeException("Lớp học đích không tồn tại."));

        // 3. THỰC THI GÁN LỚP VỚI LOGIC THÔNG MINH
        booking.setMatchedClassId(targetClass.getId());

        if (targetClass.getStatus() == ClassStatus.DRAFT) {
            // Nhét vào lớp nháp -> Đợi Admin duyệt tổng thể -> Status = PROPOSED_MATCH
            booking.setStatus(BookingStatus.PROPOSED_MATCH);
            log.info("Đã ghép User {} vào Lớp Đề Xuất (DRAFT) {}.", request.getUserId(), targetClass.getId());

        } else {
            // Lớp đã KHAI GIẢNG hoặc MỞ (OPEN)
            int currentSession = booking.getTargetSessionIndex() != null ? booking.getTargetSessionIndex() : 1;

            if (currentSession == 1) {
                // Đang chờ học Buổi 1 -> Cần đóng nốt 70% tiền -> Status = MATCHED
                booking.setStatus(BookingStatus.MATCHED);
                log.info("Đã ghép User {} vào Lớp {}. Chờ học viên thanh toán nốt 70%.", request.getUserId(), targetClass.getId());
            } else {
                // Từ Buổi 2 trở đi (Đã thanh toán full nguyên gói từ trước) -> Vào thẳng lớp luôn!
                booking.setStatus(BookingStatus.CONFIRMED);

                // Sinh luôn thẻ học viên (ClassParticipation)
                ClassParticipation participation = new ClassParticipation();
                participation.setClassId(targetClass.getId());
                Long profileId = studentProfileRepository.findByUserId(request.getUserId()).get().getId();
                participation.setStudentId(profileId);
                participation.setLeadStatus(org.example.goalinproject.class_preparation.enums.LeadStatus.CONVERTED);
                classParticipationRepository.save(participation);

                log.info("VIP: User {} được chuyển thẳng vào Lớp {} (Buổi {}). Không cần thanh toán thêm.",
                        request.getUserId(), targetClass.getId(), currentSession);
            }
        }

        classBookingRepository.save(booking);

        return true;
    }

    // =======================================================================
    // 5. LẤY CHI TIẾT HỌC SINH ĐANG CHỜ TRONG 1 Ô HEATMAP
    // =======================================================================
    // =======================================================================
    // 5. LẤY CHI TIẾT HỌC SINH ĐANG CHỜ TRONG 1 Ô HEATMAP
    // =======================================================================
    @Override
    public List<StudentInClassResponse> getStudentsByHeatmapCell(String tagKey, String timeSlot) {
        log.info("Admin is viewing Heatmap Cell - Tag: {}, TimeSlot: {}", tagKey, timeSlot);

        String exactTimeSlot = timeSlot;
        if (timeSlot.contains("_")) {
            // Cắt lấy phần giờ (VD: SAT_19 -> 19, SAT_19:30 -> 19:30)
            exactTimeSlot = timeSlot.substring(timeSlot.indexOf("_") + 1);

            // 🔥 BƯỚC QUAN TRỌNG: Khôi phục lại định dạng phút nếu bị hàm Heatmap cắt mất
            if (!exactTimeSlot.contains(":")) {
                exactTimeSlot += ":00";
            }
        }

        // 1. Gọi Query lấy danh sách các vé Booking thỏa mãn điều kiện (Giờ exactTimeSlot đã chuẩn 19:00)
        List<ClassBooking> waitingBookings = classBookingRepository.findWaitingBookingsByTagAndTime(tagKey, exactTimeSlot);

        // 2. Map sang DTO trả về cho Frontend
        return waitingBookings.stream().map(booking -> {

            // Lấy thông tin Profile để show Tên, Avatar và Nhóm tính cách
            StudentProfiles profile = studentProfileRepository.findByUserId(booking.getStudentId())
                    .orElse(null);

            return StudentInClassResponse.builder()
                    .studentId(booking.getStudentId())
                    .studentName(profile != null && profile.getFullName() != null ? profile.getFullName() : "Học viên ẩn danh")
                    .targetType(profile != null ? profile.getTargetType() : "Chưa cập nhật")
                    .discType(profile != null ? profile.getLatestDiscType() : tagKey)
                    // Vì chưa ghép vào lớp nào nên classId để null (hoặc 0)
                    .classId(null)
                    .build();

        }).collect(java.util.stream.Collectors.toList());
    }
}