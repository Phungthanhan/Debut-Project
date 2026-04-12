package org.example.goalinproject.profiles_roles.service;

import org.example.goalinproject.entity.InstructorProfile;
import org.example.goalinproject.profiles_roles.dto.request.InstructorUpdateRequest;
import org.example.goalinproject.profiles_roles.dto.response.InstructorProfileResponse;

public interface InstructorService {
    InstructorProfileResponse getCurrentLecturerProfile();
    InstructorProfile updateProfile(InstructorUpdateRequest request);

}
