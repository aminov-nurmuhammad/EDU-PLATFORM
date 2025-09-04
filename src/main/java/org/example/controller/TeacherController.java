package org.example.controller;

import org.example.request.SetJobCategoriesRequest;
import org.example.request.UpdateTeacherProfileRequest;
import org.example.response.CourseSummaryDto;
import org.example.response.PageDto;
import org.example.response.TeacherProfileDto;
import org.example.response.TeacherStatsDto;
import org.example.response.TeacherSummaryDto;
import org.example.service.TeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
public class TeacherController {
    private final TeacherService teacherService;

    @GetMapping("/{id}")
    public ResponseEntity<TeacherProfileDto> getTeacher(@PathVariable Long id) {
        return ResponseEntity.ok(teacherService.getProfile(id));
    }

    @GetMapping("/me")
    public ResponseEntity<TeacherProfileDto> myProfile() {
        return ResponseEntity.ok(teacherService.myProfile());
    }

    @PutMapping("/me")
    public ResponseEntity<TeacherProfileDto> updateMyProfile(@Valid @RequestBody UpdateTeacherProfileRequest request) {
        return ResponseEntity.ok(teacherService.updateProfile(request));
    }

    @PostMapping("/me/job-categories")
    public ResponseEntity<Void> setJobCategories(@Valid @RequestBody SetJobCategoriesRequest request) {
        teacherService.setJobCategories(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me/stats")
    public ResponseEntity<TeacherStatsDto> stats(@RequestParam(required = false) String period) {
        return ResponseEntity.ok(teacherService.getStats(period));
    }

    @GetMapping("/me/courses")
    public ResponseEntity<PageDto<CourseSummaryDto>> myCourses(@RequestParam(defaultValue = "0") int page,
                                                               @RequestParam(defaultValue = "20") int size,
                                                               @RequestParam(required = false) String status) {
        return ResponseEntity.ok(teacherService.getMyCourses(page, size, status));
    }

    @GetMapping("/search")
    public ResponseEntity<PageDto<TeacherSummaryDto>> searchTeachers(@RequestParam String q,
                                                                     @RequestParam(defaultValue = "0") int page,
                                                                     @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(teacherService.search(q, page, size));
    }
}