package org.example.repository;

import org.example.entity.Course;
import org.example.entity.enums.CourseStatus;
import org.example.entity.enums.Language;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.*;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    @Query("SELECT c FROM Course c WHERE c.status = :status")
    Page<Course> findByStatus(@Param("status") CourseStatus status, Pageable pageable);

    @Query("SELECT c FROM Course c WHERE c.status = org.example.entity.enums.CourseStatus.APPROVED")
    List<Course> findAllPublished();

    @Query("SELECT c FROM Course c WHERE c.status = org.example.entity.enums.CourseStatus.APPROVED ORDER BY c.createdAt DESC")
    List<Course> findAllPublishedOrderByCreatedAtDesc();

    @Query("SELECT c FROM Course c LEFT JOIN FETCH c.modules m LEFT JOIN FETCH m.lessons WHERE c.id = :id")
    Optional<Course> findByIdWithModulesAndLessons(@Param("id") Long id);

    @Query("SELECT c FROM Course c LEFT JOIN FETCH c.modules WHERE c.id = :id")
    Optional<Course> findByIdWithModules(@Param("id") Long id);

    @Query("SELECT c FROM Course c WHERE (:q IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%',:q,'%')) OR EXISTS (SELECT 1 FROM c.hashtags h WHERE LOWER(h) LIKE LOWER(CONCAT('%',:q,'%')))) AND (:language IS NULL OR c.language = :language)")
    Page<Course> search(@Param("q") String q,
                        @Param("subCatIds") List<Long> subCatIds,
                        @Param("language") Language language,
                        @Param("topFilter") String topFilter,
                        Pageable pageable,
                        @Param("priceMin") Double priceMin,
                        @Param("priceMax") Double priceMax,
                        @Param("starFilter") List<Integer> starFilter);

    @Query("SELECT DISTINCT c FROM Course c JOIN c.subCategories sc WHERE sc IN :subcats AND c.id <> :courseId AND c.status = org.example.entity.enums.CourseStatus.APPROVED")
    List<Course> findRelatedBySubCategories(@Param("subcats") Set<org.example.entity.SubCategory> subcats, @Param("limit") int limit);

    @Query("SELECT c FROM Course c JOIN c.subCategories sc WHERE sc IN :subcats")
    List<Course> findSimilarBySubcategories(@Param("subcats") Set<org.example.entity.SubCategory> subcats, Pageable pageable);

    @Query("SELECT COUNT(p) FROM CoursePurchase p WHERE p.course.teacher.id = :teacherId")
    Long countSalesByTeacher(@Param("teacherId") Long teacherId);

    @Query("SELECT COUNT(c) FROM Course c")
    long count();

    @Query("SELECT COALESCE(SUM(p.price),0) FROM CoursePurchase p WHERE p.course.teacher.id = :teacherId")
    BigDecimal sumEarningsByTeacherId(@Param("teacherId") Long teacherId);

    @Query("SELECT COALESCE(SUM(cp.price),0) FROM CoursePurchase cp WHERE cp.course.id = :courseId")
    Long viewsForCourse(@Param("courseId") Long courseId); // name reused from analytics - adapt as needed

    @Query("SELECT r.stars, COUNT(r) FROM RatingReview r WHERE r.course.teacher.id = :teacherId GROUP BY r.stars")
    List<Object[]> ratingDistributionRaw(@Param("teacherId") Long teacherId);

    default Map<Integer, Long> ratingDistributionForTeacher(Long teacherId) {
        Map<Integer, Long> out = new HashMap<>();
        List<Object[]> rows = ratingDistributionRaw(teacherId);
        for (Object[] row : rows) out.put(((Number)row[0]).intValue(), ((Number)row[1]).longValue());
        return out;
    }

    @Query("SELECT c FROM Course c WHERE LOWER(c.title) LIKE LOWER(CONCAT('%',:q,'%'))")
    List<Course> quickSearchByKeyword(@Param("q") String q, @Param("limit") int limit);

    @Query("SELECT c FROM Course c WHERE c.status = org.example.entity.enums.CourseStatus.APPROVED ORDER BY c.views DESC")
    List<Course> recommendedForUser(Pageable limit);

    @Query("SELECT c FROM Course c WHERE c.id = :id")
    Optional<Course> findByIdSimple(@Param("id") Long id);

    @Query("SELECT COUNT(c) FROM Course c WHERE c.teacher.id = :teacherId")
    Long countByTeacherId(@Param("teacherId") Long teacherId);

    @Query("SELECT COUNT(p) FROM CoursePurchase p WHERE p.course.teacher.id = :teacherId")
    Long countSalesByTeacherId(@Param("teacherId") Long teacherId);

    @Query("SELECT c FROM Course c WHERE c.teacher.id = :teacherId")
    Page<Course> findByTeacherId(@Param("teacherId") Long teacherId, Pageable pageable);
}
