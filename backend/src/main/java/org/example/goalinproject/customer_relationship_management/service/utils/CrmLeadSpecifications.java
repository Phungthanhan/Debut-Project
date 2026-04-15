package org.example.goalinproject.customer_relationship_management.service.utils;

import jakarta.persistence.criteria.Predicate;
import org.example.goalinproject.entity.CrmLead;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CrmLeadSpecifications {

    public static Specification<CrmLead> buildFromFilters(Map<String, Object> filters) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filters == null || filters.isEmpty()) {
                return cb.conjunction();
            }

            // 1. Lọc theo Pipeline (Luồng)
            if (filters.containsKey("pipelineId") && filters.get("pipelineId") != null) {
                Long pipelineId = Long.valueOf(filters.get("pipelineId").toString());
                predicates.add(cb.equal(root.get("pipelineId"), pipelineId));
            }

            // 2. Lọc theo nhiều Cột (Stage)
            if (filters.containsKey("stageIds") && filters.get("stageIds") instanceof List) {
                List<?> stageIds = (List<?>) filters.get("stageIds");
                if (!stageIds.isEmpty()) {
                    List<Long> parsedStageIds = stageIds.stream().map(id -> Long.valueOf(id.toString())).toList();
                    predicates.add(root.get("stageId").in(parsedStageIds));
                }
            }

            // 3. Lọc theo nhiều Tag (Khách phải có ÍT NHẤT 1 trong các Tag này)
            if (filters.containsKey("tagIds") && filters.get("tagIds") instanceof List) {
                List<?> tagIds = (List<?>) filters.get("tagIds");
                if (!tagIds.isEmpty()) {
                    List<Predicate> tagPredicates = new ArrayList<>();
                    for (Object tagIdObj : tagIds) {
                        Long tagId = Long.valueOf(tagIdObj.toString());
                        // 🌟 Dùng hàm array_position của PostgreSQL thay vì isMember
                        tagPredicates.add(cb.isNotNull(
                                cb.function("array_position", Integer.class, root.get("tagIds"), cb.literal(tagId))
                        ));
                    }
                    predicates.add(cb.or(tagPredicates.toArray(new Predicate[0])));
                }
            }

            // 4. Lọc theo Khách bị bỏ quên quá N ngày
            if (filters.containsKey("daysInactive") && filters.get("daysInactive") != null) {
                int days = Integer.parseInt(filters.get("daysInactive").toString());
                LocalDateTime thresholdDate = LocalDateTime.now().minusDays(days);

                Predicate isNull = cb.isNull(root.get("lastInteractionAt"));
                Predicate isBefore = cb.lessThan(root.get("lastInteractionAt"), thresholdDate);
                predicates.add(cb.or(isNull, isBefore));
            }

            // 5. Lọc khách của riêng 1 Sale hoặc Khách chưa có Sale
            if (filters.containsKey("assignedTo")) {
                if (filters.get("assignedTo") == null || filters.get("assignedTo").toString().equals("null")) {
                    predicates.add(cb.isNull(root.get("assignedTo")));
                } else {
                    Long saleId = Long.valueOf(filters.get("assignedTo").toString());
                    predicates.add(cb.equal(root.get("assignedTo"), saleId));
                }
            }

            // 6. Lọc theo Nguồn (UTM Source)
            if (filters.containsKey("utmSource") && filters.get("utmSource") != null) {
                String source = filters.get("utmSource").toString();
                if (!source.trim().isEmpty()) {
                    predicates.add(cb.equal(root.get("utmSource"), source.trim()));
                }
            }

            // 7. Lọc theo Khoảng thời gian tạo cố định (Date Range)
            if (filters.containsKey("dateRange") && filters.get("dateRange") instanceof List) {
                List<?> dates = (List<?>) filters.get("dateRange");
                if (dates.size() == 2) {
                    try {
                        java.time.LocalDateTime startDate = java.time.LocalDate.parse(dates.get(0).toString()).atStartOfDay();
                        java.time.LocalDateTime endDate = java.time.LocalDate.parse(dates.get(1).toString()).atTime(23, 59, 59);
                        predicates.add(cb.between(root.get("createdAt"), startDate, endDate));
                    } catch (Exception e) {
                        System.err.println("Lỗi parse ngày tháng từ dateRange: " + e.getMessage());
                    }
                }
            }

            // 8. Tìm kiếm linh hoạt
            if (filters.containsKey("searchKeyword") && filters.get("searchKeyword") != null) {
                String keyword = "%" + filters.get("searchKeyword").toString().trim().toLowerCase() + "%";
                Predicate nameLike = cb.like(cb.lower(root.get("fullName")), keyword);
                Predicate phoneLike = cb.like(root.get("phone"), keyword);
                Predicate emailLike = cb.like(cb.lower(root.get("email")), keyword);
                predicates.add(cb.or(nameLike, phoneLike, emailLike));
            }

            // 9. Lọc theo thời gian tạo Tương đối (Trong X ngày qua)
            if (filters.containsKey("createdInLastDays") && filters.get("createdInLastDays") != null) {
                try {
                    int days = Integer.parseInt(filters.get("createdInLastDays").toString());
                    LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
                    predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), cutoffDate));
                } catch (NumberFormatException e) {
                    System.err.println("Lỗi parse số ngày createdInLastDays: " + e.getMessage());
                }
            }

            // ========================================================
            // 🚫 BỘ LỌC LOẠI TRỪ (EXCLUSION / NOT IN)
            // ========================================================

            // 10. Loại trừ Nhãn (Khách hàng KHÔNG ĐƯỢC CHỨA bất kỳ Tag nào trong danh sách này)
            if (filters.containsKey("excludeTagIds") && filters.get("excludeTagIds") instanceof List) {
                List<?> excludeTagIds = (List<?>) filters.get("excludeTagIds");
                if (!excludeTagIds.isEmpty()) {
                    for (Object tagIdObj : excludeTagIds) {
                        Long tagId = Long.valueOf(tagIdObj.toString());
                        // 🌟 Dùng hàm array_position + isNull để loại trừ
                        predicates.add(cb.isNull(
                                cb.function("array_position", Integer.class, root.get("tagIds"), cb.literal(tagId))
                        ));
                    }
                }
            }

            // 11. Loại trừ Giai đoạn (Khách hàng KHÔNG NẰM TRONG các Cột/Stage này)
            if (filters.containsKey("excludeStageIds") && filters.get("excludeStageIds") instanceof List) {
                List<?> excludeStageIds = (List<?>) filters.get("excludeStageIds");
                if (!excludeStageIds.isEmpty()) {
                    List<Long> parsedExcludeStageIds = excludeStageIds.stream().map(id -> Long.valueOf(id.toString())).toList();
                    predicates.add(cb.not(root.get("stageId").in(parsedExcludeStageIds)));
                }
            }

            // ========================================================
            // 💰 BỘ LỌC TÀI CHÍNH (FINANCIAL FILTERS)
            // ========================================================

            // 12. Lọc theo Doanh thu dự kiến tối thiểu (Expected Revenue >= X)
            if (filters.containsKey("minExpectedRevenue") && filters.get("minExpectedRevenue") != null) {
                try {
                    java.math.BigDecimal minRevenue = new java.math.BigDecimal(filters.get("minExpectedRevenue").toString());
                    predicates.add(cb.greaterThanOrEqualTo(root.get("expectedRevenue"), minRevenue));
                } catch (Exception e) {
                    System.err.println("Lỗi parse minExpectedRevenue: " + e.getMessage());
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}