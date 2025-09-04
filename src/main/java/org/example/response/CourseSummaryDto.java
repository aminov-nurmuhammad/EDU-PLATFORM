package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.Course;
import org.example.entity.enums.CourseType;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseSummaryDto {
    private Long id;
    private String title;
    private String imageUrl;
    private String teacherName;
    private String teacherImage;
    private Double averageRating;
    private Long ratingCount;
    private Long views;
    private CourseType type;
    private BigDecimal price;

    public static CourseSummaryDto fromEntity(Course c) {
        return CourseSummaryDto.builder().id(c.getId()).title(c.getTitle()).averageRating(c.getAverageRating()).ratingCount(c.getRatingCount()).views(c.getViews()).price(c.getPrice()).build();
    }
}