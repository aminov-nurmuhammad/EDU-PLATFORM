package org.example.mapper;

import lombok.RequiredArgsConstructor;
import org.example.entity.Course;
import org.example.response.AdminAnalyticsDto;
import org.example.response.CourseEngagementDto;
import org.example.response.CourseProgressDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class AnalyticsMapper {

    public AdminAnalyticsDto toAdminAnalyticsDto(Long totalUsers,
                                               Long totalCourses, 
                                               Long totalPurchases, 
                                               BigDecimal totalRevenue,
                                               Long newUsersLastMonth) {
        return AdminAnalyticsDto.builder()
                .totalCourses(totalCourses)
                .totalRevenue(totalRevenue)
                .build();
    }

    public CourseEngagementDto toCourseEngagementDto(Course course,
                                                   Long totalStudents, 
                                                   Double averageProgress,
                                                   Long totalWatchTime) {
        return CourseEngagementDto.builder()
                .courseId(course.getId())
                .views(totalWatchTime != null ? totalWatchTime.intValue() : 0)
                .purchases(totalStudents != null ? totalStudents.intValue() : 0)
                .build();
    }

    public CourseProgressDto toCourseProgressDto(Course course,
                                               Long userId, 
                                               Double progressPercent,
                                               List<String> completedLessons) {
        int totalLessons = course.getModules().stream()
                .mapToInt(module -> module.getLessons().size())
                .sum();
        
        return CourseProgressDto.builder()
                .courseId(course.getId())
                .title(course.getTitle())
                .watchedCount(completedLessons != null ? completedLessons.size() : 0)
                .totalLessons(totalLessons)
                .percent(progressPercent != null ? progressPercent : 0.0)
                .build();
    }

    public Map<String, Object> toDailyStatisticsMap(Long newUsersToday,
                                                   Long newUsersYesterday, 
                                                   Long userGrowth) {
        return Map.of(
            "newUsersToday", newUsersToday,
            "newUsersYesterday", newUsersYesterday,
            "userGrowth", userGrowth,
            "growthPercentage", calculateGrowthPercentage(newUsersYesterday, userGrowth)
        );
    }

    public Map<String, Object> toTeacherStatisticsMap(Long teacherId,
                                                     Long totalCourses, 
                                                     Long publishedCourses,
                                                     Long totalSales, 
                                                     BigDecimal totalEarnings,
                                                     Double averageRating) {
        return Map.of(
            "teacherId", teacherId,
            "totalCourses", totalCourses,
            "publishedCourses", publishedCourses,
            "draftCourses", totalCourses - publishedCourses,
            "totalSales", totalSales,
            "totalEarnings", totalEarnings,
            "averageRating", averageRating != null ? averageRating : 0.0,
            "averageEarningsPerCourse", totalCourses > 0 ?
                        totalEarnings.divide(BigDecimal.valueOf(totalCourses), 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO
        );
    }

    private Double calculateCompletionRate(Long totalStudents, Double averageProgress) {
        if (totalStudents == null || totalStudents == 0 || averageProgress == null) {
            return 0.0;
        }
        return (averageProgress / 100.0) * 100.0;
    }

    private Double calculateGrowthPercentage(Long previousValue, Long growth) {
        if (previousValue == null || previousValue == 0) {
            return growth > 0 ? 100.0 : 0.0;
        }
        return ((double) growth / previousValue) * 100.0;
    }
}
