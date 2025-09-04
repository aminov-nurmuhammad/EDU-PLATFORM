package org.example.repository;

import org.example.entity.TeacherProfile;
import org.example.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherProfileRepository extends JpaRepository<TeacherProfile, Long> {

    Optional<TeacherProfile> findByUser(User user);

    Optional<TeacherProfile> findByUserId(Long userId);

    @Query("SELECT t FROM TeacherProfile t JOIN t.user u " +
            "WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%',:q,'%')) " +
            "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%',:q,'%'))")
    Page<TeacherProfile> search(@Param("q") String q, Pageable pageable);

    @Query("SELECT t FROM TeacherProfile t LEFT JOIN FETCH t.jobCategories WHERE t.id = :id")
    Optional<TeacherProfile> findByIdWithAggregates(@Param("id") Long id);

    @Query("SELECT t FROM TeacherProfile t ORDER BY t.rating DESC")
    List<TeacherProfile> findAllOrderByRatingDesc();

    @Query("SELECT t FROM TeacherProfile t JOIN t.user u " +
            "WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%',:q,'%')) " +
            "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%',:q,'%'))")
    Page<TeacherProfile> quickSearch(@Param("q") String q, Pageable pageable);
}
