package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.response.CourseSummaryDto;
import org.example.service.RecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {
    private final RecommendationService recommendationService;

    @GetMapping("/for-you")
    public ResponseEntity<List<CourseSummaryDto>> forYou(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(recommendationService.forYou(limit));
    }

    @GetMapping("/related/{courseId}")
    public ResponseEntity<List<CourseSummaryDto>> related(@PathVariable Long courseId,
                                                          @RequestParam(defaultValue = "6") int limit) {
        return ResponseEntity.ok(recommendationService.relatedCourses(courseId, limit));
    }
}