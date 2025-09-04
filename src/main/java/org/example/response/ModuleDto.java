package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.Module;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModuleDto {
    private Long id;
    private String title;
    private String description;
    private Integer orderIndex;
    private List<LessonDto> lessons;

    public static ModuleDto fromEntity(Module m) {
        return ModuleDto.builder()
                .id(m.getId())
                .title(m.getTitle())
                .description(m.getDescription())
                .orderIndex(m.getOrderIndex())
                .lessons(m.getLessons().stream()
                        .map(LessonDto::fromEntity)
                        .toList())
                .build();
    }
}
