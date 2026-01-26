package org.example.goalinproject.lecturer_profiles.service;

import org.example.goalinproject.entity.InstructorProfile;
import org.example.goalinproject.lecturer_profiles.dto.request.LecturerUpdateRequest;
import org.example.goalinproject.lecturer_profiles.dto.response.LecturerProfileResponse;

public interface LecturerService {
    LecturerProfileResponse getCurrentLecturerProfile();
    InstructorProfile updateProfile(LecturerUpdateRequest request);

}
