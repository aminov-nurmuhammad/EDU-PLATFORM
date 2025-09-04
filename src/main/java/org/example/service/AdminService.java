package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Course;
import org.example.entity.PaymentTransaction;
import org.example.entity.enums.CourseStatus;
import org.example.repository.CourseRepository;
import org.example.repository.PaymentTransactionRepository;
import org.example.repository.TeacherProfileRepository;
import org.example.request.AdminRejectRequest;
import org.example.response.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final CourseRepository courseRepository;
    private final PaymentTransactionRepository paymentRepository;
    private final TeacherProfileRepository teacherProfileRepository;

    public PageDto<CourseDto> pendingCourses(int page, int size) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "requestedForReviewAt")
        );

        Page<Course> pg = courseRepository.findByStatus(CourseStatus.PENDING_REVIEW, pageable);

        List<CourseDto> items = pg.getContent()
                .stream()
                .map(c -> new CourseDto(
                        c.getId(),
                        c.getTeacher().getId(),
                        c.getTitle(),
                        c.getDescription(),
                        c.getType(),
                        c.getPrice(),
                        c.getLanguage(),
                        null,
                        c.getHashtags(),
                        c.getWhatsYouGet(),
                        c.getForWhom(),
                        c.getAverageRating(),
                        c.getRatingCount(),
                        c.getViews(),
                        c.getStatus(),
                        c.getCreatedAt(),
                        c.getUpdatedAt()
                ))
                .collect(Collectors.toList());

        return new PageDto<>(items, pg.getTotalElements(), pg.getNumber(), pg.getSize());
    }

    @Transactional
    public void approveCourse(Long id) {
        Course c = courseRepository.findById(id).orElseThrow();
        c.setStatus(CourseStatus.APPROVED);
        c.setApprovedAt(Instant.now());
        courseRepository.save(c);
    }

    @Transactional
    public void rejectCourse(Long id, AdminRejectRequest request) {
        Course c = courseRepository.findById(id).orElseThrow();
        c.setStatus(CourseStatus.REJECTED);
        c.setAdminRejectionReason(request.getReason());
        c.setUpdatedAt(Instant.now());
        courseRepository.save(c);
    }

    public PageDto<PaymentTransactionDto> listTransactions(int page, int size) {
        Pageable p = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<PaymentTransaction> pg = paymentRepository.findAll(p);
        List<PaymentTransactionDto> items = pg.getContent().stream().map(PaymentTransactionDto::fromEntity).collect(Collectors.toList());
        return new PageDto<>(items, pg.getTotalElements(), pg.getNumber(), pg.getSize());
    }

    public List<TeacherSummaryDto> listTeachers(int page, int size) {
        List<TeacherSummaryDto> allTeachers = teacherProfileRepository.findAll().stream().map(TeacherSummaryDto::fromEntity).collect(Collectors.toList());
        
        // Use page and size for pagination
        int start = page * size;
        int end = Math.min(start + size, allTeachers.size());
        
        if (start >= allTeachers.size()) {
            return new ArrayList<>();
        }
        
        return allTeachers.subList(start, end);
    }

    public AdminAnalyticsDto getOverview() {
        AdminAnalyticsDto dto = new AdminAnalyticsDto();
        dto.setTotalRevenue(paymentRepository.totalRevenue());
        dto.setTotalCourses(courseRepository.count());
        return dto;
    }
}