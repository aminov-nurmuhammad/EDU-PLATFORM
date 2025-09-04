package org.example.service;

import org.example.entity.Course;
import org.example.repository.CourseRepository;
import org.example.response.CourseSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {
    private final CourseRepository courseRepository;

    public List<CourseSummaryDto> forYou(int limit) {
        return courseRepository.recommendedForUser(Pageable.ofSize(limit)).stream().map(CourseSummaryDto::fromEntity).collect(Collectors.toList());
    }

    public List<CourseSummaryDto> relatedCourses(Long courseId, int limit) {
        Course c = courseRepository.findById(courseId).orElseThrow();
        return courseRepository.findRelatedBySubCategories(c.getSubCategories(), limit).stream().map(CourseSummaryDto::fromEntity).collect(Collectors.toList());
    }
}