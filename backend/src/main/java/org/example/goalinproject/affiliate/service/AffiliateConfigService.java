package org.example.goalinproject.affiliate.service;

import org.example.goalinproject.affiliate.dto.request.AffiliateRankRequest;
import org.example.goalinproject.affiliate.dto.response.AffiliateRankIdResponse;
import org.example.goalinproject.affiliate.dto.response.AffiliateRankResponse;

import java.util.List;

public interface AffiliateConfigService {
    List<AffiliateRankResponse> getAllRanks();
    AffiliateRankIdResponse saveRank(AffiliateRankRequest request);
}
