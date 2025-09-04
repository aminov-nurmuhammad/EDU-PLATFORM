package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.enums.CourseStatus;
import org.example.entity.enums.CourseType;
import org.example.entity.enums.Language;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseDto {
    private Long id;
    private Long teacherId;
    private String title;
    private String description;
    private CourseType type;
    private BigDecimal price;
    private Language language;
    private List<ModuleDto> modules;
    private List<String> hashtags;
    private List<String> whatsYouGet;
    private List<String> forWhom;
    private Double averageRating;
    private Long ratingCount;
    private Long views;
    private CourseStatus status;
    private Instant createdAt;
    private Instant updatedAt;

    public static CourseDto fromEntity(org.example.entity.Course course) {
        return CourseDto.builder()
                .id(course.getId())
                .teacherId(course.getTeacher().getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .type(course.getType())
                .price(course.getPrice())
                .language(course.getLanguage())
                .modules(course.getModules().stream()
                        .map(org.example.response.ModuleDto::fromEntity)
                        .toList())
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
}