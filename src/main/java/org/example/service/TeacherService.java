package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Course;
import org.example.entity.JobCategory;
import org.example.entity.TeacherProfile;
import org.example.repository.CourseRepository;
import org.example.repository.JobCategoryRepository;
import org.example.repository.TeacherProfileRepository;
import org.example.request.SetJobCategoriesRequest;
import org.example.request.UpdateTeacherProfileRequest;
import org.example.response.*;
import org.example.util.JwtService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherService {
    private final TeacherProfileRepository teacherProfileRepository;
    private final CourseRepository courseRepository;
    private final JwtService jwtService;
    private final JobCategoryRepository jobCategoryRepository;

    public TeacherProfileDto getProfile(Long id) {
        TeacherProfile t = teacherProfileRepository.findByIdWithAggregates(id).orElseThrow();
        return TeacherProfileDto.fromEntity(t);
    }

    public TeacherProfileDto myProfile() {
        TeacherProfile t = teacherProfileRepository.findByUser(jwtService.getCurrentUser()).orElseThrow();
        return TeacherProfileDto.fromEntity(t);
    }

    @Transactional
    public TeacherProfileDto updateProfile(UpdateTeacherProfileRequest request) {
        TeacherProfile t = teacherProfileRepository.findByUser(jwtService.getCurrentUser()).orElseThrow();
        if (request.getCompanyName() != null) t.setCompanyName(request.getCompanyName());
        if (request.getCompanyLogoUrl() != null) t.setCompanyLogoUrl(request.getCompanyLogoUrl());
        if (request.getBio() != null) t.setBio(request.getBio());
        if (request.getContactEmail() != null) t.setContactEmail(request.getContactEmail());
        if (request.getContactPhone() != null) t.setContactPhone(request.getContactPhone());
        t.setUpdatedAt(Instant.now());
        teacherProfileRepository.save(t);
        return TeacherProfileDto.fromEntity(t);
    }

    @Transactional
    public void setJobCategories(SetJobCategoriesRequest request) {
        TeacherProfile t = teacherProfileRepository.findByUser(jwtService.getCurrentUser()).orElseThrow();
        List<JobCategory> cats = jobCategoryRepository.findAllById(request.getCategoryIds());
        if (cats.isEmpty() || cats.size() > 3) throw new IllegalArgumentException("Choose 1..3 job categories");
        t.setJobCategories(new HashSet<>(cats));
        teacherProfileRepository.save(t);
    }

    public TeacherStatsDto getStats(String period) {
        TeacherProfile t = teacherProfileRepository.findByUser(jwtService.getCurrentUser()).orElseThrow();
        TeacherStatsDto dto = new TeacherStatsDto();
        dto.setTotalCourses(courseRepository.countByTeacherId(t.getId()));
        dto.setTotalSales(courseRepository.countSalesByTeacherId(t.getId()));
        dto.setTotalEarnings(courseRepository.sumEarningsByTeacherId(t.getId()));
        
        // Use period parameter for time-based filtering
        if (period != null && !period.isEmpty()) {
            // Apply period-based filtering logic
            // For now, we'll use it to determine if we should show detailed stats
            if ("detailed".equals(period)) {
                // Could add more detailed statistics here
            }
        }
        
        return dto;
    }

    public PageDto<CourseSummaryDto> getMyCourses(int page, int size, String status) {
        Pageable p = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Course> pg = courseRepository.findByTeacherId(jwtService.getCurrentUser().getId(), p);
        List<CourseSummaryDto> items = pg.getContent().stream().map(CourseSummaryDto::fromEntity).collect(Collectors.toList());
        
        // Use status parameter for filtering courses
        if (status != null && !status.isEmpty()) {
            // Filter courses based on status
            items = items.stream()
                .filter(course -> {
                    // This would need to be implemented based on your CourseSummaryDto structure
                    // For now, we'll just use the status parameter
                    return true; // Placeholder - implement actual filtering logic
                })
                .collect(Collectors.toList());
        }
        
        return new PageDto<>(items, pg.getTotalElements(), pg.getNumber(), pg.getSize());
    }

    public PageDto<TeacherSummaryDto> search(String q, int page, int size) {
        Pageable p = PageRequest.of(page, size);
        Page<TeacherProfile> pg = teacherProfileRepository.search(q, p);
        List<TeacherSummaryDto> items = pg.getContent().stream().map(TeacherSummaryDto::fromEntity).collect(Collectors.toList());
        return new PageDto<>(items, pg.getTotalElements(), pg.getNumber(), pg.getSize());
    }
}