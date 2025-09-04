package org.example.service;

import org.example.repository.CoursePurchaseRepository;
import org.example.repository.CourseRepository;
import org.example.response.CourseEngagementDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final CourseRepository courseRepository;
    private final CoursePurchaseRepository purchaseRepository;

    public Map<String, Object> teacherDemographics(Long teacherId) {
        Map<String, Object> out = new HashMap<>();
        out.put("ageBuckets", purchaseRepository.countByTeacherAgeBuckets(teacherId));
        out.put("gender", purchaseRepository.countByTeacherGender(teacherId));
        return out;
    }

    public Map<Integer, Long> ratingDistribution(Long teacherId) {
        return courseRepository.ratingDistributionForTeacher(teacherId);
    }

    public CourseEngagementDto courseEngagement(Long courseId) {
        CourseEngagementDto dto = new CourseEngagementDto();
        dto.setCourseId(courseId);
        dto.setViews(courseRepository.viewsForCourse(courseId));
        dto.setPurchases(purchaseRepository.countByCourseId(courseId));
        return dto;
    }
}