package org.example.controller;

import org.example.entity.enums.Language;
import org.example.request.CreateCourseRequest;
import org.example.request.CreateModuleRequest;
import org.example.request.CreateRatingRequest;
import org.example.request.ReorderModulesRequest;
import org.example.request.UpdateCourseRequest;
import org.example.response.CourseDto;
import org.example.response.CourseProgressDto;
import org.example.response.CourseSummaryDto;
import org.example.response.ModuleDto;
import org.example.response.PageDto;
import org.example.response.RatingReviewDto;
import org.example.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService courseService;

    @PostMapping
    public ResponseEntity<CourseDto> createCourse(@Valid @RequestBody CreateCourseRequest request) {
        return ResponseEntity.ok(courseService.createCourse(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseDto> updateCourse(@PathVariable Long id, @Valid @RequestBody UpdateCourseRequest request) {
        return ResponseEntity.ok(courseService.updateCourse(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseDto> getCourse(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseWithDetails(id));
    }

    @GetMapping
    public ResponseEntity<PageDto<CourseSummaryDto>> listCourses(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) List<Long> subCatIds,
            @RequestParam(required = false) Language language,
            @RequestParam(defaultValue = "all") String topFilter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "relevance") String sortBy,
            @RequestParam(required = false) Double priceMin,
            @RequestParam(required = false) Double priceMax,
            @RequestParam(required = false) List<Integer> starFilter) {
        return ResponseEntity.ok(courseService.searchCourses(q, subCatIds, language, topFilter, page, size, sortBy, priceMin, priceMax, starFilter));
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<Void> publishCourse(@PathVariable Long id) {
        courseService.requestPublish(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/unpublish")
    public ResponseEntity<Void> unpublishCourse(@PathVariable Long id) {
        courseService.unpublishCourse(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/modules")
    public ResponseEntity<ModuleDto> addModule(@PathVariable Long id, @Valid @RequestBody CreateModuleRequest request) {
        return ResponseEntity.ok(courseService.addModule(id, request));
    }

    @PostMapping("/{courseId}/reorder-modules")
    public ResponseEntity<Void> reorderModules(@PathVariable Long courseId, @Valid @RequestBody ReorderModulesRequest request) {
        courseService.reorderModules(courseId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/recommendations")
    public ResponseEntity<List<CourseSummaryDto>> recommendations(@PathVariable Long id, @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(courseService.recommendSimilarCourses(id, limit));
    }

    @PostMapping("/{id}/rate")
    public ResponseEntity<RatingReviewDto> rateCourse(@PathVariable Long id, @Valid @RequestBody CreateRatingRequest request) {
        return ResponseEntity.ok(courseService.rateCourse(id, request));
    }

    @GetMapping("/{id}/reviews")
    public ResponseEntity<List<RatingReviewDto>> getReviews(@PathVariable Long id,
                                                            @RequestParam(defaultValue = "0") int page,
                                                            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(courseService.getReviews(id, page, size));
    }

    @PostMapping("/{id}/view")
    public ResponseEntity<Void> viewCourse(@PathVariable Long id, @RequestParam(required = false) Long userId) {
        courseService.recordView(id, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/save")
    public ResponseEntity<Void> saveCourse(@PathVariable Long id) {
        courseService.saveCourseForCurrentUser(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/save")
    public ResponseEntity<Void> unsaveCourse(@PathVariable Long id) {
        courseService.removeSavedCourse(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my/saved")
    public ResponseEntity<List<CourseSummaryDto>> mySavedCourses() {
        return ResponseEntity.ok(courseService.mySavedCourses());
    }

    @GetMapping("/my/in-progress")
    public ResponseEntity<List<CourseProgressDto>> myInProgress(@RequestParam(defaultValue = "0") int page,
                                                                @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(courseService.myInProgress(page, size));
    }

    @GetMapping("/my/completed")
    public ResponseEntity<List<CourseProgressDto>> myCompleted(@RequestParam(defaultValue = "0") int page,
                                                               @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(courseService.myCompleted(page, size));
    }
}