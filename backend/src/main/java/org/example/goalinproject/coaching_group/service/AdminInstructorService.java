package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.response.InstructorResponse;
import java.util.List;

public interface AdminInstructorService {
    List<InstructorResponse> getAvailableInstructors();
}
