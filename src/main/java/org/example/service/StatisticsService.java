package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Course;
import org.example.entity.CoursePurchase;
import org.example.entity.User;
import org.example.repository.CoursePurchaseRepository;
import org.example.repository.CourseRepository;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatisticsService {
    
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CoursePurchaseRepository coursePurchaseRepository;
    
    public Map<String, Object> getPlatformStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalCourses", courseRepository.count());
        stats.put("totalPurchases", coursePurchaseRepository.count());
        BigDecimal totalRevenue = coursePurchaseRepository.findAll().stream()
                .map(CoursePurchase::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalRevenue", totalRevenue);
        List<Course> publishedCourses = courseRepository.findAllPublished();
        stats.put("publishedCourses", publishedCourses.size());
        stats.put("averageCourseRating", publishedCourses.stream()
                .mapToDouble(Course::getAverageRating)
                .average()
                .orElse(0.0));
        Instant thirtyDaysAgo = Instant.now().minusSeconds(30 * 24 * 60 * 60);
        long newUsersLastMonth = userRepository.findAll().stream()
                .filter(user -> user.getCreatedAt() != null && user.getCreatedAt().isAfter(thirtyDaysAgo))
                .count();
        stats.put("newUsersLastMonth", newUsersLastMonth);
        
        return stats;
    }
    
    public Map<String, Object> getTeacherStatistics(Long teacherId) {
        Map<String, Object> stats = new HashMap<>();
        long totalCourses = courseRepository.countByTeacherId(teacherId);
        long publishedCourses = courseRepository.findByTeacherId(teacherId, null).stream()
                .filter(Course::isPublished)
                .count();
        
        stats.put("totalCourses", totalCourses);
        stats.put("publishedCourses", publishedCourses);
        stats.put("draftCourses", totalCourses - publishedCourses);
        long totalSales = coursePurchaseRepository.countSalesByTeacherId(teacherId);
        BigDecimal totalEarnings = courseRepository.sumEarningsByTeacherId(teacherId);
        stats.put("totalSales", totalSales);
        stats.put("totalEarnings", totalEarnings);
        Map<Integer, Long> ratingDistribution = courseRepository.ratingDistributionForTeacher(teacherId);
        stats.put("ratingDistribution", ratingDistribution);
        
        double averageRating = courseRepository.findByTeacherId(teacherId, null).stream()
                .mapToDouble(Course::getAverageRating)
                .average()
                .orElse(0.0);
        stats.put("averageRating", averageRating);
        
        return stats;
    }
    
    public Map<String, Object> getCourseStatistics(Long courseId) {
        Map<String, Object> stats = new HashMap<>();
        
        Course course = courseRepository.findById(courseId).orElse(null);
        if (course == null) {
            return stats;
        }
        
        stats.put("courseId", courseId);
        stats.put("title", course.getTitle());
        stats.put("views", course.getViews());
        stats.put("averageRating", course.getAverageRating());
        stats.put("ratingCount", course.getRatingCount());
        stats.put("status", course.getStatus());
        stats.put("published", course.isPublished());
        long totalPurchases = coursePurchaseRepository.countByCourseId(courseId);
        stats.put("totalPurchases", totalPurchases);
        BigDecimal totalRevenue = coursePurchaseRepository.findAll().stream()
                .filter(purchase -> purchase.getCourse().getId().equals(courseId))
                .map(CoursePurchase::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalRevenue", totalRevenue);
        
        return stats;
    }
    
    public Map<String, Object> getDailyStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        Instant todayStart = today.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant yesterdayStart = yesterday.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant yesterdayEnd = todayStart.minusSeconds(1);
        long newUsersToday = userRepository.findAll().stream()
                .filter(user -> user.getCreatedAt() != null && user.getCreatedAt().isAfter(todayStart))
                .count();
        long newUsersYesterday = userRepository.findAll().stream()
                .filter(user -> user.getCreatedAt() != null && 
                        user.getCreatedAt().isAfter(yesterdayStart) && 
                        user.getCreatedAt().isBefore(yesterdayEnd))
                .count();
        
        stats.put("newUsersToday", newUsersToday);
        stats.put("newUsersYesterday", newUsersYesterday);
        stats.put("userGrowth", newUsersToday - newUsersYesterday);
        
        return stats;
    }
}
