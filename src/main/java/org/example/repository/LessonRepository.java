package org.example.repository;

import org.example.entity.Lesson;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    @Query("SELECT l FROM Lesson l LEFT JOIN FETCH l.files WHERE l.id = :id")
    Optional<Lesson> findByIdWithFiles(@Param("id") Long id);
}
