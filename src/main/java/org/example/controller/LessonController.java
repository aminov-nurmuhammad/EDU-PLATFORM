package org.example.controller;

import org.example.request.LessonFileRequest;
import org.example.request.MarkWatchedRequest;
import org.example.response.LessonDto;
import org.example.service.LessonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
public class LessonController {
    private final LessonService lessonService;

    @GetMapping("/{id}")
    public ResponseEntity<LessonDto> getLesson(@PathVariable Long id) {
        return ResponseEntity.ok(lessonService.getLesson(id));
    }

    @PostMapping("/{id}/files")
    public ResponseEntity<Void> uploadLessonFiles(@PathVariable Long id, @Valid @RequestBody List<LessonFileRequest> files) {
        lessonService.addFiles(id, files);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/mark-watched")
    public ResponseEntity<Void> markWatched(@PathVariable Long id, @Valid @RequestBody MarkWatchedRequest request) {
        lessonService.markWatched(id, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Void> startLesson(@PathVariable Long id) {
        lessonService.startLesson(id);
        return ResponseEntity.ok().build();
    }
}