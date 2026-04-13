package org.example.goalinproject.lecturer_profiles.service;

import org.example.goalinproject.entity.InstructorProfile;
import org.example.goalinproject.lecturer_profiles.dto.request.LecturerUpdateRequest;
import org.example.goalinproject.lecturer_profiles.dto.response.InstructorProfileResponse;

import java.util.List;

public interface LecturerService {
    InstructorProfileResponse getCurrentLecturerProfile();
    InstructorProfile updateProfile(LecturerUpdateRequest request);
    /// Lấy danh sách giảng viên đang hoạt động
    List<InstructorProfileResponse> getAllActiveLecturers();
}
