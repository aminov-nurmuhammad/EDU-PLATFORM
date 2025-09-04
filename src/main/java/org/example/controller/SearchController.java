package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.response.CourseSummaryDto;
import org.example.response.TeacherSummaryDto;
import org.example.service.SearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {
    private final SearchService searchService;

    @GetMapping("/courses/quick")
    public ResponseEntity<List<CourseSummaryDto>> quickSearch(@RequestParam String q,
                                                              @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(searchService.quickCourseSearch(q, limit));
    }

    @GetMapping("/teachers/quick")
    public ResponseEntity<List<TeacherSummaryDto>> quickTeacherSearch(@RequestParam String q,
                                                                      @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(searchService.quickTeacherSearch(q, limit));
    }
}