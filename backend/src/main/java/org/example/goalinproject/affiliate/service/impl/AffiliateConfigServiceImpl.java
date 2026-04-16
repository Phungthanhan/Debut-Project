package org.example.goalinproject.affiliate.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.affiliate.dto.request.AffiliateRankRequest;
import org.example.goalinproject.affiliate.dto.response.AffiliateRankIdResponse;
import org.example.goalinproject.affiliate.dto.response.AffiliateRankResponse;
import org.example.goalinproject.affiliate.service.AffiliateConfigService;
import org.example.goalinproject.entity.AffiliateRank;
import org.example.goalinproject.repository.AffiliateRankRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AffiliateConfigServiceImpl implements AffiliateConfigService {

    private final AffiliateRankRepository rankRepository;

    // =========================================================
    // API 1.9: Lấy danh sách cấu hình cấp bậc
    // =========================================================
    @Override
    public List<AffiliateRankResponse> getAllRanks() {
        return rankRepository.findAll().stream()
                .map(rank -> AffiliateRankResponse.builder()
                        .id(rank.getId())
                        .name(rank.getName())
                        .kpiConditions(rank.getKpiConditions())
                        .build())
                .toList();
    }

    // =========================================================
    // API 1.10: Thêm hoặc Sửa cấu hình cấp bậc
    // =========================================================
    @Override
    @Transactional
    public AffiliateRankIdResponse saveRank(AffiliateRankRequest request) {
        AffiliateRank rank;

        // Nếu có ID -> Cập nhật Cấp bậc cũ
        if (request.getId() != null) {
            rank = rankRepository.findById(request.getId())
                    .orElseThrow(() -> new RuntimeException("Cấp bậc không tồn tại trong hệ thống"));
        }
        // Nếu không có ID -> Thêm mới Cấp bậc
        else {
            rank = new AffiliateRank();
        }

        rank.setName(request.getName());

        // Tránh lỗi null pointer nếu Frontend không gửi lên
        if (request.getKpiConditions() != null) {
            rank.setKpiConditions(request.getKpiConditions());
        } else if (rank.getKpiConditions() == null) {
            rank.setKpiConditions(new HashMap<>());
        }

        rank = rankRepository.save(rank);

        return AffiliateRankIdResponse.builder()
                .id(rank.getId())
                .build();
    }
}
