package org.example.goalinproject.class_service_management.service;

import org.example.goalinproject.class_service_management.dto.request.CreateScheduleRequest;
import org.example.goalinproject.class_service_management.dto.request.GenerateScheduleRequest;
import org.example.goalinproject.class_service_management.dto.request.SearchAvailableInstructorRequest;
import org.example.goalinproject.class_service_management.dto.response.AvailabilityCheckResponse;
import org.example.goalinproject.class_service_management.dto.response.InstructorProfileDTO;
import org.example.goalinproject.class_service_management.dto.response.ScheduleDTO;
import org.example.goalinproject.entity.ClassSchedule;
import org.example.goalinproject.entity.InstructorAvailability;

import java.time.LocalDateTime;
import java.util.List;

public interface ScheduleService {

    AvailabilityCheckResponse checkInstructorAvailability(Long instructorId, LocalDateTime startTime, LocalDateTime endTime);

    // Tạo lịch học cho lớp (lẻ)
    ClassSchedule createSchedule(Long classId, CreateScheduleRequest request);

    // 👇 ĐỔI SANG DTO ĐỂ TRẢ VỀ GIỜ ĐÃ CONVERT
    List<ScheduleDTO> getSchedulesByClass(Long classId);

    // Xóa lịch
    void deleteSchedule(Long scheduleId);

    // Sửa thông tin buổi học
    ClassSchedule updateSchedule(Long scheduleId, CreateScheduleRequest request);

    // Tạo lịch tự động (hàng loạt)
    void generateSchedules(Long classId, GenerateScheduleRequest request);

    // 👇 SỬA DÒNG NÀY: Đổi từ List<ClassSchedule> thành List<ScheduleDTO>
    List<ScheduleDTO> getInstructorSchedules(Long instructorId);

    // 👇 HÀM MỚI (BẠN ĐANG THIẾU CÁI NÀY)
    List<InstructorProfileDTO> findAvailableInstructors(SearchAvailableInstructorRequest request);

    List<InstructorAvailability> getAggregatedFreeSlots(LocalDateTime from, LocalDateTime to);
}