package org.example.goalinproject.profiles_roles.service;

import org.example.goalinproject.entity.StudentProfiles;
import org.example.goalinproject.profiles_roles.dto.request.StudentProfileUpdateRequest;

public interface StudentService {
    void updateStudentProfile(Long userId, StudentProfileUpdateRequest request);
    StudentProfiles getStudentProfile(Long userId);
}
