package com.education.platform.service;

import com.education.platform.entity.Lesson;
import com.education.platform.entity.Module;
import com.education.platform.repository.LessonRepository;
import com.education.platform.repository.ModuleRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LessonService {
    
    private final LessonRepository lessonRepository;
    private final ModuleRepository moduleRepository;
    
    @Transactional
    public Lesson createLesson(Long moduleId, String title, String content, String videoUrl, Integer orderIndex) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new IllegalArgumentException("Module not found with id: " + moduleId));
        
        Lesson lesson = new Lesson();
        lesson.setModule(module);
        lesson.setTitle(title);
        lesson.setContent(content);
        lesson.setVideoUrl(videoUrl);
        lesson.setOrderIndex(orderIndex);
        
        return lessonRepository.save(lesson);
    }
    
    public List<Lesson> getLessonsByModule(Long moduleId) {
        return lessonRepository.findByModuleId(moduleId);
    }
    
    public Lesson getLessonById(Long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found with id: " + id));
    }
    
    @Transactional
    public Lesson updateLesson(Long id, String title, String content, String videoUrl) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found"));
        
        if (title != null) {
            lesson.setTitle(title);
        }
        if (content != null) {
            lesson.setContent(content);
        }
        if (videoUrl != null) {
            lesson.setVideoUrl(videoUrl);
        }
        
        return lessonRepository.save(lesson);
    }
    
    @Transactional
    public void deleteLesson(Long id) {
        lessonRepository.deleteById(id);
    }
}






