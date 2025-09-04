package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Module;
import org.example.repository.ModuleRepository;
import org.example.request.UpdateModuleRequest;
import org.example.response.ModuleDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ModuleService {
    private final ModuleRepository moduleRepository;

    public ModuleDto getModule(Long id) {
        Module m = moduleRepository.findByIdWithLessons(id).orElseThrow();
        return ModuleDto.fromEntity(m);
    }

    @Transactional
    public ModuleDto updateModule(Long id, UpdateModuleRequest request) {
        Module m = moduleRepository.findById(id).orElseThrow();
        if (request.getTitle() != null) m.setTitle(request.getTitle());
        if (request.getDescription() != null) m.setDescription(request.getDescription());
        moduleRepository.save(m);
        return ModuleDto.fromEntity(m);
    }

    @Transactional
    public void deleteModule(Long id) {
        Module m = moduleRepository.findById(id).orElseThrow();
        moduleRepository.delete(m);
    }
}