package org.example.goalinproject.terms.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.TermOfService;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.entity.UserTermAcceptance;
import org.example.goalinproject.repository.TermOfServiceRepository;
import org.example.goalinproject.repository.UserTermAcceptanceRepository;
import org.example.goalinproject.terms.dto.request.CreateTermRequest;
import org.example.goalinproject.terms.enums.TermType;
import org.example.goalinproject.terms.service.TermOfServiceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TermOfServiceServiceImpl implements TermOfServiceService {
    private final TermOfServiceRepository termRepository;
    private final UserTermAcceptanceRepository acceptanceRepository;

    @Override
    public List<TermOfService> getAllByType(TermType type) {
        return termRepository.findByTermTypeOrderByCreatedAtDesc(type);
    }
    @Override
    @Transactional
    public TermOfService createTerm(CreateTermRequest request, User currentUser) {
        if (Boolean.TRUE.equals(request.getIsActive())) {
            termRepository.deactivateOldTermsByType(request.getTermType());
        }

        TermOfService term = TermOfService.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .termType(request.getTermType())
                .referenceId(request.getReferenceId())
                .version(request.getVersion())
                .isActive(request.getIsActive() != null ? request.getIsActive() : false)
                .createdBy(currentUser.getId())
                .build();

        return termRepository.save(term);
    }

    @Override
    @Transactional
    public void activateTerm(Long termId) {
        TermOfService targetTerm = termRepository.findById(termId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Điều khoản với ID: " + termId));

        termRepository.deactivateOldTermsByType(targetTerm.getTermType());

        targetTerm.setIsActive(true);
        termRepository.save(targetTerm);
    }

    @Override
    public Optional<TermOfService> getActiveTerm(TermType type) {
        return termRepository.findFirstByTermTypeAndIsActiveTrueOrderByCreatedAtDesc(type);
    }

    @Override
    @Transactional
    public void acceptTerm(Long termId, User currentUser, String ipAddress) {
        if (acceptanceRepository.existsByUserIdAndTermId(currentUser.getId(), termId)) {
            return;
        }

        UserTermAcceptance acceptance = UserTermAcceptance.builder()
                .userId(currentUser.getId())
                .termId(termId)
                .ipAddress(ipAddress)
                .build();

        acceptanceRepository.save(acceptance);
    }

    @Override
    public boolean checkUserAcceptedActiveTerm(User currentUser, TermType type) {
        Optional<TermOfService> activeTerm = getActiveTerm(type);

        if (activeTerm.isEmpty()) {
            return true;
        }
        return acceptanceRepository.existsByUserIdAndTermId(currentUser.getId(), activeTerm.get().getId());
    }
}
