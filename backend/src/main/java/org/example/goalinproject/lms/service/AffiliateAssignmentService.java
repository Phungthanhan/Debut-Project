package org.example.goalinproject.lms.service;

import org.example.goalinproject.affiliate.dto.response.AffiliateProfileResponse;
import org.example.goalinproject.lms.dto.request.AssignPathRequest;
import org.example.goalinproject.lms.dto.request.BulkAssignPathRequest;
import org.example.goalinproject.lms.dto.request.ExtendDeadlineRequest;

import java.util.List;

public interface AffiliateAssignmentService {
    // 1. Lấy danh sách nhân sự (Đã tối ưu siêu tốc)
    List<AffiliateProfileResponse> getAllAffiliatesWithPaths();

    // 2. Gán/Gỡ lộ trình cho cá nhân
    void assignPathToAffiliate(AssignPathRequest request);

    // 3. Gán/Gỡ lộ trình hàng loạt
    void bulkAssignPathToAffiliates(BulkAssignPathRequest request);

    // 4. Gia hạn Deadline
    void extendAffiliateDeadline(Long userId, ExtendDeadlineRequest request);
}