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
        // 🔥 LOGIC MỚI: Chỉ cần dựa vào TermType để de-active các điều khoản cũ
        if (Boolean.TRUE.equals(request.getIsActive())) {
            termRepository.deactivateOldTermsByType(request.getTermType());
        }

        TermOfService term = TermOfService.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .termType(request.getTermType())
                // ReferenceId vẫn lưu vào DB (nếu có truyền) nhưng không dùng để query nữa
                .referenceId(request.getReferenceId())
                .version(request.getVersion())
                .isActive(request.getIsActive() != null ? request.getIsActive() : false)
                .createdBy(currentUser.getId())
                .build();

        return termRepository.save(term);
    }

    @Override
    public Optional<TermOfService> getActiveTerm(TermType type) {
        // 🔥 LOGIC MỚI: Bỏ qua referenceId, tìm luôn Điều khoản active nhất của loại này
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
        // 🔥 LOGIC MỚI: Không cần truyền referenceId xuống nữa
        Optional<TermOfService> activeTerm = getActiveTerm(type);

        if (activeTerm.isEmpty()) {
            return true; // Không có điều khoản nào -> Mặc định pass
        }
        return acceptanceRepository.existsByUserIdAndTermId(currentUser.getId(), activeTerm.get().getId());
    }
}
