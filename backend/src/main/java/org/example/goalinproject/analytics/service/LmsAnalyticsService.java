package org.example.goalinproject.analytics.service;

import org.example.goalinproject.analytics.dto.response.CourseMetricsResponse;
import org.example.goalinproject.analytics.dto.response.UserAlertResponse;

import java.util.List;
import java.util.Map;

public interface LmsAnalyticsService {
    List<CourseMetricsResponse> getCourseMetrics();
    List<UserAlertResponse> getAtRiskUsers();
    Map<String, Object> getDashboardOverview();
}