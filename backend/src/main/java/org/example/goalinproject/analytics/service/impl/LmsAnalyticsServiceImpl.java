package org.example.goalinproject.analytics.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.analytics.dto.response.CourseMetricsResponse;
import org.example.goalinproject.analytics.dto.response.UserAlertResponse;
import org.example.goalinproject.analytics.repository.LmsAnalyticsRepository;
import org.example.goalinproject.analytics.service.LmsAnalyticsService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LmsAnalyticsServiceImpl implements LmsAnalyticsService {

    private final LmsAnalyticsRepository analyticsRepository;

    @Override
    public List<CourseMetricsResponse> getCourseMetrics() {
        List<Map<String, Object>> results = analyticsRepository.getMandatoryCourseProgress();

        return results.stream().map(row -> CourseMetricsResponse.builder()
                .courseId(((Number) row.get("courseid")).longValue())
                .courseTitle((String) row.get("coursetitle"))
                .isMandatory(true)
                .totalActiveUsers(((Number) row.get("totalactiveusers")).longValue())
                .totalCompleted(((Number) row.get("totalcompleted")).longValue())
                .build()
        ).collect(Collectors.toList());
    }

    @Override
    public List<UserAlertResponse> getAtRiskUsers() {
        List<Map<String, Object>> results = analyticsRepository.getUsersWithHighFailureRate();

        return results.stream().map(row -> UserAlertResponse.builder()
                .userId(((Number) row.get("userid")).longValue())
                .email((String) row.get("email"))
                .failedAttempts(((Number) row.get("failedattempts")).longValue())
                .build()
        ).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getDashboardOverview() {
        return Map.of(
                "courseMetrics", getCourseMetrics(),
                "atRiskUsers", getAtRiskUsers()
        );
    }
}