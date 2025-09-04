package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Lesson;
import org.example.entity.LessonFile;
import org.example.entity.LessonProgress;
import org.example.entity.User;
import org.example.repository.LessonFileRepository;
import org.example.repository.LessonProgressRepository;
import org.example.repository.LessonRepository;
import org.example.request.LessonFileRequest;
import org.example.request.MarkWatchedRequest;
import org.example.response.LessonDto;
import org.example.util.JwtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LessonService {
    private final LessonRepository lessonRepository;
    private final LessonFileRepository lessonFileRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final JwtService jwtService;

    public LessonDto getLesson(Long id) {
        Lesson l = lessonRepository.findByIdWithFiles(id).orElseThrow();
        return LessonDto.fromEntity(l);
    }

    @Transactional
    public void addFiles(Long id, List<LessonFileRequest> files) {
        Lesson lesson = lessonRepository.findById(id).orElseThrow();
        List<LessonFile> entity = files.stream().map(r -> {
            LessonFile f = new LessonFile();
            f.setLesson(lesson);
            f.setTitle(r.getTitle());
            f.setUrl(r.getUrl());
            return f;
        }).collect(Collectors.toList());
        lessonFileRepository.saveAll(entity);
    }

    @Transactional
    public void markWatched(Long id, MarkWatchedRequest request) {
        User u = jwtService.getCurrentUser();
        Lesson l = lessonRepository.findById(id).orElseThrow();
        LessonProgress p = lessonProgressRepository.findByUserIdAndLessonId(u.getId(), id).orElseGet(() -> {
            LessonProgress np = new LessonProgress();
            np.setLesson(l);
            np.setUser(u);
            np.setCreatedAt(Instant.now());
            return np;
        });
        p.setPercent(request.getPercent() == null ? 100.0 : request.getPercent());
        p.setWatched(p.getPercent() >= 99.0);
        p.setWatchedAt(Instant.now());
        lessonProgressRepository.save(p);
    }

    @Transactional
    public void startLesson(Long id) {
        Lesson l = lessonRepository.findById(id).orElseThrow();
        User u = jwtService.getCurrentUser();
        
        // Create or update lesson progress
        LessonProgress p = lessonProgressRepository.findByUserIdAndLessonId(u.getId(), id).orElseGet(() -> {
            LessonProgress np = new LessonProgress();
            np.setLesson(l);
            np.setUser(u);
            np.setCreatedAt(Instant.now());
            return np;
        });
        
        // Mark as started (0% progress)
        p.setPercent(0.0);
        p.setWatched(false);
        lessonProgressRepository.save(p);
    }
}