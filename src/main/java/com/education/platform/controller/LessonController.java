package com.education.platform.controller;

import com.education.platform.dto.LessonDTO;
import com.education.platform.mapper.LessonMapper;
import com.education.platform.service.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
public class LessonController {
    
    private final LessonService lessonService;
    private final LessonMapper lessonMapper;
    
    @PostMapping
    public ResponseEntity<LessonDTO> createLesson(@RequestBody CreateLessonRequest request) {
        var lesson = lessonService.createLesson(
                request.moduleId(),
                request.title(),
                request.content(),
                request.videoUrl(),
                request.orderIndex()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(lessonMapper.toDTO(lesson));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<LessonDTO> getLessonById(@PathVariable Long id) {
        var lesson = lessonService.getLessonById(id);
        return ResponseEntity.ok(lessonMapper.toDTO(lesson));
    }
    
    @GetMapping("/module/{moduleId}")
    public ResponseEntity<List<LessonDTO>> getLessonsByModule(@PathVariable Long moduleId) {
        return ResponseEntity.ok(lessonMapper.toDTOList(lessonService.getLessonsByModule(moduleId)));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<LessonDTO> updateLesson(@PathVariable Long id, @RequestBody UpdateLessonRequest request) {
        var lesson = lessonService.updateLesson(id, request.title(), request.content(), request.videoUrl());
        return ResponseEntity.ok(lessonMapper.toDTO(lesson));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }
    
    public record CreateLessonRequest(Long moduleId, String title, String content, String videoUrl, Integer orderIndex) {}
    public record UpdateLessonRequest(String title, String content, String videoUrl) {}
}


