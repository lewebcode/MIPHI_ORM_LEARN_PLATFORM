package com.education.platform.controller;

import com.education.platform.dto.ModuleDTO;
import com.education.platform.mapper.ModuleMapper;
import com.education.platform.service.ModuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/modules")
@RequiredArgsConstructor
public class ModuleController {
    
    private final ModuleService moduleService;
    private final ModuleMapper moduleMapper;
    
    @PostMapping
    public ResponseEntity<ModuleDTO> createModule(@RequestBody CreateModuleRequest request) {
        var module = moduleService.createModule(
                request.courseId(),
                request.title(),
                request.description(),
                request.orderIndex()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(moduleMapper.toDTO(module));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ModuleDTO> getModuleById(@PathVariable Long id) {
        var module = moduleService.getModuleById(id);
        return ResponseEntity.ok(moduleMapper.toDTO(module));
    }
    
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<ModuleDTO>> getModulesByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(moduleMapper.toDTOList(moduleService.getModulesByCourse(courseId)));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ModuleDTO> updateModule(@PathVariable Long id, @RequestBody UpdateModuleRequest request) {
        var module = moduleService.updateModule(id, request.title(), request.description(), request.orderIndex());
        return ResponseEntity.ok(moduleMapper.toDTO(module));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModule(@PathVariable Long id) {
        moduleService.deleteModule(id);
        return ResponseEntity.noContent().build();
    }
    
    public record CreateModuleRequest(Long courseId, String title, String description, Integer orderIndex) {}
    public record UpdateModuleRequest(String title, String description, Integer orderIndex) {}
}


