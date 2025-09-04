package org.example.repository;

import org.example.entity.RatingReview;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RatingReviewRepository extends JpaRepository<RatingReview, Long> {
    @Query("SELECT r FROM RatingReview r WHERE r.author.id = :authorId AND r.course.id = :courseId")
    Optional<RatingReview> findByAuthorIdAndCourseId(@Param("authorId") Long authorId, @Param("courseId") Long courseId);

    @Query("SELECT r FROM RatingReview r WHERE r.course.id = :courseId")
    Page<RatingReview> findByCourseId(@Param("courseId") Long courseId, Pageable pageable);

    @Query("SELECT AVG(r.stars) FROM RatingReview r WHERE r.course.id = :courseId")
    Optional<Double> averageForCourse(@Param("courseId") Long courseId);

    @Query("SELECT COUNT(r) FROM RatingReview r WHERE r.course.id = :courseId")
    Long countByCourseId(@Param("courseId") Long courseId);
}
