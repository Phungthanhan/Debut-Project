package org.example.goalinproject.workshop_management.service;

import jakarta.servlet.http.HttpServletResponse;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.entity.WorkshopProposal;
import org.example.goalinproject.profiles_roles.dto.response.InstructorDashboardResponse;
import org.example.goalinproject.workshop_management.dto.request.WorkshopClassUpdateRequest;
import org.example.goalinproject.workshop_management.dto.request.WorkshopContentRequest;
import org.example.goalinproject.workshop_management.dto.request.WorkshopProposalRequest;
import org.example.goalinproject.workshop_management.dto.request.WorkshopRuleRequest;
import org.example.goalinproject.workshop_management.dto.response.UserSearchResponse;
import org.example.goalinproject.workshop_management.dto.response.WorkshopProposalResponse;
import org.example.goalinproject.workshop_management.dto.response.WorkshopResponse;

import java.io.IOException;
import java.util.List;

public interface WorkshopService {
    WorkshopProposal createProposal(WorkshopProposalRequest req);
    WorkshopProposal updateContent(Long id, WorkshopContentRequest req);
    WorkshopProposal updateProposal(Long id, WorkshopProposalRequest req);
    List<WorkshopProposalResponse> getMyProposals();
    List<WorkshopProposalResponse> getAllProposals();
    WorkshopProposal getProposalDetail(Long id);
    WorkshopProposal approveProposal(Long id);
    WorkshopProposal rejectProposal(Long id, String reason);
    List<WorkshopResponse> getAllWorkshops();
    ClassEntity getWorkshopDetail(Long id);
    ClassEntity updateWorkshopInfo(Long id, WorkshopClassUpdateRequest req);
    ClassEntity updateRules(Long id, WorkshopRuleRequest req);
    ClassEntity publishWorkshop(Long id);
    ClassEntity cancelWorkshop(Long id,String reason);
    void exportRegistrations(Long id, HttpServletResponse response) throws IOException;
    WorkshopProposal submitProposal(Long id);
    WorkshopResponse getWorkshopDetailDTO(Long id);
    void instructorConfirmSchedule(Long proposalId);
    void handleOperatorDecision(Long classId, boolean isAccepted);
    InstructorDashboardResponse getInstructorDashboardStats();
    void deleteWorkshop(Long id);
    ClassEntity createWorkshopDirectly(WorkshopClassUpdateRequest req);
    List<User> getAllInstructors();
    List<UserSearchResponse> searchInstructors(String keyword);
    List<UserSearchResponse> searchOperators(String keyword);
    void instructorRejectSchedule(Long proposalId, String reason);
}
