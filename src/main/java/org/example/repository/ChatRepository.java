package org.example.repository;

import org.example.entity.Chat;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChatRepository extends JpaRepository<Chat, Long> {
    Optional<Chat> findByRelatedCourseId(Long courseId);

    @Query("SELECT c FROM Chat c WHERE c.id = :id")
    Optional<Chat> findByIdSimple(@Param("id") Long id);
}
