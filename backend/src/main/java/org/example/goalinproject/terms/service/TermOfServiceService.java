package org.example.goalinproject.terms.service;

import org.example.goalinproject.entity.TermOfService;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.terms.dto.request.CreateTermRequest;
import org.example.goalinproject.terms.enums.TermType;

import java.util.List;
import java.util.Optional;

public interface TermOfServiceService {
    List<TermOfService> getAllByType(TermType type);
    TermOfService createTerm(CreateTermRequest request, User currentUser);
    Optional<TermOfService> getActiveTerm(TermType type, Long referenceId);
    void acceptTerm(Long termId, User currentUser, String ipAddress);
    boolean checkUserAcceptedActiveTerm(User currentUser, TermType type, Long referenceId);
}
