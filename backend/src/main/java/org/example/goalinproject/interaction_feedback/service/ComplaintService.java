package org.example.goalinproject.interaction_feedback.service;

import org.example.goalinproject.entity.Complaint;
import org.example.goalinproject.interaction_feedback.dto.request.ComplaintRequest;
import org.example.goalinproject.repository.StudentProfileRepository;

import java.util.List;

public interface ComplaintService {
     Complaint create(ComplaintRequest req);

     List<Complaint> getMyFeedbacks();

     Complaint getDetail(Long id);
}
