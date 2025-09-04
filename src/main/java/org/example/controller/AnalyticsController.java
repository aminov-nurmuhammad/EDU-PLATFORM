package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.response.CourseEngagementDto;
import org.example.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    @GetMapping("/teacher/{teacherId}/demographics")
    public ResponseEntity<Map<String, Object>> teacherDemographics(@PathVariable Long teacherId) {
        return ResponseEntity.ok(analyticsService.teacherDemographics(teacherId));
    }

    @GetMapping("/teacher/{teacherId}/rating-distribution")
    public ResponseEntity<Map<Integer, Long>> ratingDistribution(@PathVariable Long teacherId) {
        return ResponseEntity.ok(analyticsService.ratingDistribution(teacherId));
    }

    @GetMapping("/course/{courseId}/engagement")
    public ResponseEntity<CourseEngagementDto> courseEngagement(@PathVariable Long courseId) {
        return ResponseEntity.ok(analyticsService.courseEngagement(courseId));
    }
}