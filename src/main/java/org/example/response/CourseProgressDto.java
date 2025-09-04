package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.Course;
import org.example.entity.CoursePurchase;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseProgressDto {
    private Long courseId;
    private String title;
    private int watchedCount;
    private int totalLessons;
    private double percent;

    public static CourseProgressDto fromPurchase(CoursePurchase p) {
        Course c = p.getCourse();
        return CourseProgressDto.builder().courseId(c.getId()).title(c.getTitle()).build();
    }
}