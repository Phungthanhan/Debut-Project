package org.example.goalinproject.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.example.goalinproject.customer_relationship_management.dto.request.LeadSearchRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class CrmLeadCustomRepositoryImpl implements CrmLeadCustomRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<LeadListResponse> searchLeadsDynamic(LeadSearchRequest request, Pageable pageable) {
        // 🌟 BỔ SUNG COALESCE: Lấy Tên và SĐT từ Profile, nếu null thì lấy từ cột JSON custom_data
        // 🌟 Lấy thẳng fullName và phone từ bảng crm_leads (hoặc profile nếu đã link)
        StringBuilder sql = new StringBuilder(
                "SELECT l.id, l.student_id, l.stage_id, l.expected_revenue, l.assigned_to, l.utm_source, l.created_at, " +
                        "COALESCE(sp.full_name, l.full_name) as display_name, " +
                        "COALESCE(sp.phone, l.phone) as display_phone "
        );

        Map<String, Object> parameters = new HashMap<>();
        appendFromAndJoins(sql, request);
        appendWhereConditions(sql, parameters, request, null);

        sql.append(" ORDER BY l.created_at DESC ");

        Query query = entityManager.createNativeQuery(sql.toString());
        parameters.forEach(query::setParameter);

        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();
        List<LeadListResponse> content = new ArrayList<>();

        for (Object[] row : rows) {
            content.add(LeadListResponse.builder()
                    .id(((Number) row[0]).longValue())
                    .studentId(row[1] != null ? ((Number) row[1]).longValue() : null)
                    .stageId(row[2] != null ? ((Number) row[2]).longValue() : null)
                    .expectedRevenue(row[3] != null ? new BigDecimal(row[3].toString()) : BigDecimal.ZERO)
                    .assignedTo(row[4] != null ? ((Number) row[4]).longValue() : null)
                    .utmSource(row[5] != null ? (String) row[5] : null)
                    .createdAt(parseToLocalDateTime(row[6]))
                    // 🌟 Map Tên và SĐT từ kết quả COALESCE
                    .studentName(row[7] != null ? (String) row[7] : null)
                    .phone(row[8] != null ? (String) row[8] : null)
                    .build());
        }

        long total = countDynamic(request, null);

        return new PageImpl<>(content, pageable, total);
    }

    @Override
    public long countLeadsByStageIdAndFilter(Long stageId, LeadSearchRequest request) {
        return countDynamic(request, stageId);
    }

    @Override
    public BigDecimal sumExpectedRevenueByStageIdAndFilter(Long stageId, LeadSearchRequest request) {
        StringBuilder sql = new StringBuilder("SELECT SUM(l.expected_revenue) ");
        Map<String, Object> parameters = new HashMap<>();

        appendFromAndJoins(sql, request);
        appendWhereConditions(sql, parameters, request, stageId);

        Query query = entityManager.createNativeQuery(sql.toString());
        parameters.forEach(query::setParameter);

        Object result = query.getSingleResult();
        return result != null ? new BigDecimal(result.toString()) : BigDecimal.ZERO;
    }

    private LocalDateTime parseToLocalDateTime(Object dateObj) {
        if (dateObj == null) return null;
        if (dateObj instanceof java.time.Instant) {
            return ((java.time.Instant) dateObj).atZone(ZoneId.systemDefault()).toLocalDateTime();
        }
        if (dateObj instanceof java.time.LocalDateTime) {
            return (java.time.LocalDateTime) dateObj;
        }
        if (dateObj instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) dateObj).toLocalDateTime();
        }
        return null;
    }

    private long countDynamic(LeadSearchRequest request, Long forcedStageId) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(l.id) ");
        Map<String, Object> parameters = new HashMap<>();

        appendFromAndJoins(sql, request);
        appendWhereConditions(sql, parameters, request, forcedStageId);

        Query query = entityManager.createNativeQuery(sql.toString());
        parameters.forEach(query::setParameter);

        Object result = query.getSingleResult();
        return result != null ? ((Number) result).longValue() : 0L;
    }

    private void appendFromAndJoins(StringBuilder sql, LeadSearchRequest request) {
        sql.append("FROM crm_leads l ");
        sql.append("LEFT JOIN student_profiles sp ON l.student_id = sp.user_id ");
        // 🌟 KHÔNG CẦN JOIN BẢNG crm_lead_tags NỮA VÌ ĐÃ DÙNG ARRAY!
    }

    private void appendWhereConditions(StringBuilder sql, Map<String, Object> parameters, LeadSearchRequest request, Long forcedStageId) {
        sql.append(" WHERE 1=1 ");

        if (forcedStageId != null) {
            sql.append(" AND l.stage_id = :forcedStageId ");
            parameters.put("forcedStageId", forcedStageId);
        } else if (request != null && request.getStageId() != null) {
            sql.append(" AND l.stage_id = :stageId ");
            parameters.put("stageId", request.getStageId());
        }

        if (request == null) return;

        // 🌟 TÌM KIẾM THEO TỪ KHÓA (Tên, Số điện thoại, Email) - Hỗ trợ cả bảng Profile và Lead
        if (request.getKeyword() != null && !request.getKeyword().trim().isEmpty()) {
            sql.append(" AND (sp.full_name ILIKE :keyword " +
                    "OR sp.phone ILIKE :keyword " +
                    "OR l.full_name ILIKE :keyword " +
                    "OR l.phone ILIKE :keyword " +
                    "OR l.email ILIKE :keyword) ");
            parameters.put("keyword", "%" + request.getKeyword().trim() + "%");
        }

        if (request.getPipelineId() != null) {
            sql.append(" AND l.pipeline_id = :pipelineId ");
            parameters.put("pipelineId", request.getPipelineId());
        }

        if (request.getAssignedTo() != null) {
            sql.append(" AND l.assigned_to = :assignedTo ");
            parameters.put("assignedTo", request.getAssignedTo());
        }

        // 🌟 ĐÂY CHÍNH LÀ NƠI XỬ LÝ CHECKBOX "AO CHUNG" (LỖ HỔNG 400 BAD REQUEST)
        if (Boolean.TRUE.equals(request.getUnassignedOnly())) {
            sql.append(" AND l.assigned_to IS NULL ");
        }

        if (request.getUtmSource() != null && !request.getUtmSource().trim().isEmpty()) {
            sql.append(" AND l.utm_source = :utmSource ");
            parameters.put("utmSource", request.getUtmSource());
        }

        if (request.getFromDate() != null) {
            sql.append(" AND l.created_at >= :fromDate ");
            parameters.put("fromDate", request.getFromDate());
        }

        if (request.getToDate() != null) {
            sql.append(" AND l.created_at <= :toDate ");
            parameters.put("toDate", request.getToDate());
        }

        // 🌟 Lọc Tag tốc độ cao trên cột Mảng (Array) của PostgreSQL
        if (request.getTagId() != null) {
            sql.append(" AND :tagId = ANY(l.tag_ids) ");
            parameters.put("tagId", request.getTagId());
        }

        if (request.getScore() != null) {
            sql.append(" AND l.total_score >= :score ");
            parameters.put("score", request.getScore());
        }
    }
}