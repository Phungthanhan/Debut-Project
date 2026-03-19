package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.BookClassRequest;
import org.example.goalinproject.coaching_group.dto.request.CancelClassRequest;
import org.example.goalinproject.coaching_group.dto.request.PayFinalRequest;
import org.example.goalinproject.coaching_group.dto.response.*;

import java.util.List;

public interface CoachingClassService {
    List<RecommendedClassResponse> getRecommendedClasses(Long userId);

    // 1. Đặt cọc (VNPAY)
    PaymentRedirectResponse bookAndDeposit(Long userId, Long blueprintId, BookClassRequest request, String clientIp);

    // 2. Đóng nốt (Ví Refund hoặc VNPAY)
    PaymentRedirectResponse payFinal(Long userId, Long matchedClassId, PayFinalRequest request, String clientIp);

    CancelPreviewResponse previewCancelRefund(Long userId, Long classId); // classId có thể là blueprintId (đang chờ) hoặc matchedClassId (đã ghép)

    CancelClassResponse cancelClassAndRefund(Long userId, Long classId, CancelClassRequest request);
}
