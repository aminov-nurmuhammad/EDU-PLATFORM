package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.response.CourseSummaryDto;
import org.example.response.JobCategoryDto;
import org.example.response.TeacherSummaryDto;
import org.example.service.HomeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/home")
@RequiredArgsConstructor
class HomeController {
    private final HomeService homeService;

    @GetMapping("/top-courses")
    public ResponseEntity<List<CourseSummaryDto>> topCourses(@RequestParam(defaultValue = "10") int limit,
                                                             @RequestParam(defaultValue = "sales") String sortBy) {
        return ResponseEntity.ok(homeService.getTopCourses(limit, sortBy));
    }

    @GetMapping("/new-courses")
    public ResponseEntity<List<CourseSummaryDto>> newCourses(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(homeService.getNewCourses(limit));
    }

    @GetMapping("/featured-teachers")
    public ResponseEntity<List<TeacherSummaryDto>> featuredTeachers(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(homeService.getFeaturedTeachers(limit));
    }

    @GetMapping("/categories-overview")
    public ResponseEntity<List<JobCategoryDto>> categoriesOverview() {
        return ResponseEntity.ok(homeService.getCategoriesOverview());
    }
}