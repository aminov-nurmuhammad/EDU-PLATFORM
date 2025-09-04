package org.example.mapper;

import lombok.RequiredArgsConstructor;
import org.example.entity.Lesson;
import org.example.response.LessonDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Professional Lesson Mapper
 * Handles transformations between Lesson entities and DTOs
 */
@Component
@RequiredArgsConstructor
public class LessonMapper {

    /**
     * Map Lesson entity to LessonDto
     */
    public LessonDto toLessonDto(Lesson lesson) {
        if (lesson == null) {
            return null;
        }

        return LessonDto.builder()
                .id(lesson.getId())
                .title(lesson.getTitle())
                .description(lesson.getDescription())
                .videoUrl(lesson.getVideoUrl())
                .orderIndex(lesson.getOrderIndex())
                .build();
    }

    /**
     * Map list of Lesson entities to LessonDto list
     */
    public List<LessonDto> toLessonDtoList(List<Lesson> lessons) {
        if (lessons == null) {
            return List.of();
        }

        return lessons.stream()
                .map(this::toLessonDto)
                .collect(Collectors.toList());
    }

    /**
     * Map Lesson entity to LessonDto with progress
     */
    public LessonDto toLessonDtoWithProgress(Lesson lesson, boolean isWatched, Double progressPercent) {
        LessonDto dto = toLessonDto(lesson);
        if (dto != null) {
            // Note: These fields need to exist in LessonDto
            // dto.setWatched(isWatched);
            // dto.setProgressPercent(progressPercent);
        }
        return dto;
    }
}
