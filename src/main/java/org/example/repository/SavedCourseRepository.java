package org.example.repository;

import org.example.entity.SavedCourse;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SavedCourseRepository extends JpaRepository<SavedCourse, Long> {
    boolean existsByUserIdAndCourseId(Long userId, Long courseId);
    List<SavedCourse> findByUserId(Long userId);
    @Modifying
    @Query("DELETE FROM SavedCourse s WHERE s.user.id = :userId AND s.course.id = :courseId")
    void deleteByUserIdAndCourseId(@Param("userId") Long userId, @Param("courseId") Long courseId);
}
