package org.example.mapper;

import lombok.RequiredArgsConstructor;
import org.example.entity.Course;
import org.example.response.CourseDto;
import org.example.response.CourseSummaryDto;
import org.example.response.ModuleDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CourseMapper {

    private final ModuleMapper moduleMapper;
    private final LessonMapper lessonMapper;

    public CourseDto toCourseDto(Course course) {
        if (course == null) {
            return null;
        }

        return CourseDto.builder()
                .id(course.getId())
                .teacherId(course.getTeacher().getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .type(course.getType())
                .price(course.getPrice())
                .language(course.getLanguage())
                .modules(course.getModules().stream()
                        .map(moduleMapper::toModuleDto)
                        .collect(Collectors.toList()))
                .hashtags(course.getHashtags())
                .whatsYouGet(course.getWhatsYouGet())
                .forWhom(course.getForWhom())
                .averageRating(course.getAverageRating())
                .ratingCount(course.getRatingCount())
                .views(course.getViews())
                .status(course.getStatus())
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .build();
    }

    public CourseSummaryDto toCourseSummaryDto(Course course) {
        if (course == null) {
            return null;
        }

        return CourseSummaryDto.builder()
                .id(course.getId())
                .title(course.getTitle())
                .imageUrl(course.getImageUrl())
                .teacherName(course.getTeacher().getUser().getFirstName() + " " + course.getTeacher().getUser().getLastName())
                .teacherImage(course.getTeacher().getUser().getProfileImageUrl())
                .averageRating(course.getAverageRating())
                .ratingCount(course.getRatingCount())
                .views(course.getViews())
                .type(course.getType())
                .price(course.getPrice())
                .build();
    }

    public List<CourseSummaryDto> toCourseSummaryDtoList(List<Course> courses) {
        if (courses == null) {
            return List.of();
        }

        return courses.stream()
                .map(this::toCourseSummaryDto)
                .collect(Collectors.toList());
    }

    public CourseDto toCourseDtoWithLimitedModules(Course course, int maxModules) {
        CourseDto dto = toCourseDto(course);
        if (dto != null && dto.getModules() != null) {
            List<ModuleDto> limitedModules = dto.getModules().stream()
                    .limit(maxModules)
                    .collect(Collectors.toList());
            dto.setModules(limitedModules);
        }
        return dto;
    }
}
