package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.Lesson;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LessonDto {
    private Long id;
    private String title;
    private String description;
    private String videoUrl;
    private Integer orderIndex;
    private List<LessonFileDto> files;

    public static LessonDto fromEntity(Lesson l) {
        return LessonDto.builder().id(l.getId()).title(l.getTitle()).description(l.getDescription()).videoUrl(l.getVideoUrl()).orderIndex(l.getOrderIndex()).build();
    }
}
