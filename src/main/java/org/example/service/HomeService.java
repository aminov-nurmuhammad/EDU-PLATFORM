package org.example.service;

import org.example.entity.Course;
import org.example.repository.CourseRepository;
import org.example.repository.JobCategoryRepository;
import org.example.repository.TeacherProfileRepository;
import org.example.response.CourseSummaryDto;
import org.example.response.JobCategoryDto;
import org.example.response.TeacherSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HomeService {
    private final CourseRepository courseRepository;
    private final TeacherProfileRepository teacherProfileRepository;
    private final JobCategoryRepository jobCategoryRepository;

    public List<CourseSummaryDto> getTopCourses(int limit, String sortBy) {
        List<Course> published = courseRepository.findAllPublished();
        Comparator<Course> cmp = switch (sortBy) {
            case "views" -> Comparator.comparingLong(Course::getViews).reversed();
            case "rating" -> Comparator.comparingDouble(Course::getAverageRating).reversed();
            case "sales" -> Comparator.comparingLong(Course::getSalesCount).reversed();
            default -> Comparator.comparingDouble(Course::getAverageRating).reversed();
        };
        return published.stream().sorted(cmp).limit(limit).map(CourseSummaryDto::fromEntity).collect(Collectors.toList());
    }

    public List<CourseSummaryDto> getNewCourses(int limit) {
        return courseRepository.findAllPublishedOrderByCreatedAtDesc().stream().limit(limit).map(CourseSummaryDto::fromEntity).collect(Collectors.toList());
    }

    public List<TeacherSummaryDto> getFeaturedTeachers(int limit) {
        return teacherProfileRepository.findAllOrderByRatingDesc().stream().limit(limit).map(TeacherSummaryDto::fromEntity).collect(Collectors.toList());
    }

    public List<JobCategoryDto> getCategoriesOverview() {
        return jobCategoryRepository.findAllTopLevel().stream().map(JobCategoryDto::fromEntity).collect(Collectors.toList());
    }
}