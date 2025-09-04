package org.example.repository;

import org.example.entity.CoursePurchase;
import org.example.entity.enums.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoursePurchaseRepository extends JpaRepository<CoursePurchase, Long> {

    Page<CoursePurchase> findByBuyerId(Long buyerId, Pageable pageable);

    @Query("SELECT cp FROM CoursePurchase cp WHERE cp.buyer.id = :buyerId AND cp.course.status = :status")
    List<CoursePurchase> findByBuyerIdAndStatus(Long buyerId, TransactionStatus status);
    default List<CoursePurchase> findInProgressByUserId(Long userId) {
        return findByBuyerIdAndStatus(userId, TransactionStatus.IN_PROGRESS);
    }

    default List<CoursePurchase> findCompletedByUserId(Long userId) {
        return findByBuyerIdAndStatus(userId, TransactionStatus.COMPLETED);
    }

    @Query("SELECT COUNT(cp) FROM CoursePurchase cp WHERE cp.course.id = :courseId")
    Long countByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT FUNCTION('age_bucket', u.dateOfBirth) as bucket, COUNT(cp) FROM CoursePurchase cp JOIN cp.buyer u WHERE cp.course.teacher.id = :teacherId GROUP BY bucket")
    List<Object[]> countByTeacherAgeBuckets(@Param("teacherId") Long teacherId);

    @Query("SELECT u.gender, COUNT(cp) FROM CoursePurchase cp JOIN cp.buyer u WHERE cp.course.teacher.id = :teacherId GROUP BY u.gender")
    List<Object[]> countByTeacherGender(@Param("teacherId") Long teacherId);

    boolean existsByBuyerAndCourse(org.example.entity.User buyer, org.example.entity.Course course);

    void deleteByTransactionId(String transactionId);

    @Query("SELECT COUNT(cp) FROM CoursePurchase cp WHERE cp.course.teacher.id = :teacherId")
    Long countSalesByTeacherId(@Param("teacherId") Long teacherId);
}
