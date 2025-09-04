package org.example.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateLessonRequest {
    private Long moduleId;
    private String title;
    private String description;
    private String videoUrl;
    private Integer orderIndex;
    private List<LessonFileRequest> files;
}
