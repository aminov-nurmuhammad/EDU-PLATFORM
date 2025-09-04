package org.example.mapper;

import lombok.RequiredArgsConstructor;
import org.example.entity.Module;
import org.example.response.ModuleDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ModuleMapper {

    private final LessonMapper lessonMapper;

    public ModuleDto toModuleDto(Module module) {
        if (module == null) {
            return null;
        }

        return ModuleDto.builder()
                .id(module.getId())
                .title(module.getTitle())
                .description(module.getDescription())
                .orderIndex(module.getOrderIndex())
                .lessons(module.getLessons().stream()
                        .map(lessonMapper::toLessonDto)
                        .collect(Collectors.toList()))
                .build();
    }

    public List<ModuleDto> toModuleDtoList(List<Module> modules) {
        if (modules == null) {
            return List.of();
        }

        return modules.stream()
                .map(this::toModuleDto)
                .collect(Collectors.toList());
    }

    public ModuleDto toModuleDtoWithoutLessons(Module module) {
        if (module == null) {
            return null;
        }

        return ModuleDto.builder()
                .id(module.getId())
                .title(module.getTitle())
                .description(module.getDescription())
                .orderIndex(module.getOrderIndex())
                .build();
    }
}

