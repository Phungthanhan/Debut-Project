package org.example.goalinproject.interaction_feedback.service;

import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.ClassParticipation;
import org.example.goalinproject.interaction_feedback.dto.response.MyEnrollmentResponse;
import org.example.goalinproject.interaction_feedback.dto.response.ProgramResponse;

import java.util.List;

public interface CommunityService {
    List<ProgramResponse> getPrograms();
    ClassEntity getProgramDetail(Long id);
    String checkEnrollmentStatus(Long programId);
    ClassParticipation enroll(Long programId);
    void cancelEnrollment(Long enrollmentId);
    List<MyEnrollmentResponse> getMyEnrollments();
}
