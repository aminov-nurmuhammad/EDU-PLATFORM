package org.example.controller;

import org.example.request.AdminRejectRequest;
import org.example.response.AdminAnalyticsDto;
import org.example.response.CourseDto;
import org.example.response.PageDto;
import org.example.response.PaymentTransactionDto;
import org.example.response.TeacherSummaryDto;
import org.example.service.AdminService;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;

    @GetMapping("/courses/pending")
    public ResponseEntity<PageDto<CourseDto>> pendingCourses(@RequestParam(defaultValue = "0") int page,
                                                             @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(adminService.pendingCourses(page, size));
    }

    @PostMapping("/courses/{id}/approve")
    public ResponseEntity<Void> approve(@PathVariable Long id) {
        adminService.approveCourse(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/courses/{id}/reject")
    public ResponseEntity<Void> reject(@PathVariable Long id, @Valid @RequestBody AdminRejectRequest request) {
        adminService.rejectCourse(id, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/transactions")
    public ResponseEntity<PageDto<PaymentTransactionDto>> transactions(@RequestParam(defaultValue = "0") int page,
                                                                       @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(adminService.listTransactions(page, size));
    }

    @GetMapping("/analytics-overview")
    public ResponseEntity<AdminAnalyticsDto> analyticsOverview() {
        return ResponseEntity.ok(adminService.getOverview());
    }

    @GetMapping("/teachers")
    public ResponseEntity<List<TeacherSummaryDto>> listTeachers(@RequestParam(defaultValue = "0") int page,
                                                                @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(adminService.listTeachers(page, size));
    }
}