package org.example.goalinproject.customer_relationship_management.service.utils;

import jakarta.persistence.criteria.Predicate;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.entity.CrmLeadTag; // Entity của bảng trung gian crm_lead_tags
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
                    List<Long> parsedTagIds = tagIds.stream().map(id -> Long.valueOf(id.toString())).toList();
                    // Subquery truy vấn chéo sang bảng crm_lead_tags
                    var subquery = query.subquery(Long.class);
                    var subRoot = subquery.from(CrmLeadTag.class);
                    subquery.select(subRoot.get("leadId"))
                            .where(subRoot.get("tagId").in(parsedTagIds));
                    predicates.add(root.get("id").in(subquery));
                }
            }

            // 4. Lọc theo Khách bị bỏ quên quá N ngày (lastInteractionAt)
            if (filters.containsKey("daysInactive") && filters.get("daysInactive") != null) {
                int days = Integer.parseInt(filters.get("daysInactive").toString());
                LocalDateTime thresholdDate = LocalDateTime.now().minusDays(days);

                // Lọc những khách có lastInteractionAt trước ngày threshold HOẶC NULL (chưa từng tương tác)
                Predicate isNull = cb.isNull(root.get("lastInteractionAt"));
                Predicate isBefore = cb.lessThan(root.get("lastInteractionAt"), thresholdDate);
                predicates.add(cb.or(isNull, isBefore));
            }

            // 5. Lọc khách của riêng 1 Sale hoặc Khách chưa có Sale
            if (filters.containsKey("assignedTo")) {
                if (filters.get("assignedTo") == null || filters.get("assignedTo").toString().equals("null")) {
                    predicates.add(cb.isNull(root.get("assignedTo"))); // Lọc khách trong Ao chung
                } else {
                    Long saleId = Long.valueOf(filters.get("assignedTo").toString());
                    predicates.add(cb.equal(root.get("assignedTo"), saleId));
                }
            }

            // 🌟 Xử lý Lọc theo Nguồn (UTM Source)
            if (filters.containsKey("utmSource") && filters.get("utmSource") != null) {
                String source = filters.get("utmSource").toString();
                if (!source.trim().isEmpty()) {
                    predicates.add(cb.equal(root.get("utmSource"), source.trim()));
                }
            }

            // 🌟 Xử lý Lọc theo Khoảng thời gian tạo (Date Range)
            if (filters.containsKey("dateRange") && filters.get("dateRange") != null) {
                List<String> dates = (List<String>) filters.get("dateRange");
                if (dates != null && dates.size() == 2) {
                    // Parse chuỗi YYYY-MM-DD thành LocalDateTime (từ 00:00:00 ngày bắt đầu đến 23:59:59 ngày kết thúc)
                    java.time.LocalDateTime startDate = java.time.LocalDate.parse(dates.get(0)).atStartOfDay();
                    java.time.LocalDateTime endDate = java.time.LocalDate.parse(dates.get(1)).atTime(23, 59, 59);

                    predicates.add(cb.between(root.get("createdAt"), startDate, endDate));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
