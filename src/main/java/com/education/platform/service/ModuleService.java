package com.education.platform.service;

import com.education.platform.entity.Module;
import com.education.platform.entity.Course;
import com.education.platform.repository.ModuleRepository;
import com.education.platform.repository.CourseRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ModuleService {
    
    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;
    
    @Transactional
    public Module createModule(Long courseId, String title, String description, Integer orderIndex) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with id: " + courseId));
        
        Module module = new Module();
        module.setCourse(course);
        module.setTitle(title);
        module.setDescription(description);
        module.setOrderIndex(orderIndex);
        
        return moduleRepository.save(module);
    }
    
    public List<Module> getModulesByCourse(Long courseId) {
        return moduleRepository.findByCourseId(courseId);
    }
    
    public Module getModuleById(Long id) {
        return moduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Module not found with id: " + id));
    }
    
    @Transactional
    public Module updateModule(Long id, String title, String description, Integer orderIndex) {
        Module module = moduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Module not found"));
        
        if (title != null) {
            module.setTitle(title);
        }
        if (description != null) {
            module.setDescription(description);
        }
        if (orderIndex != null) {
            module.setOrderIndex(orderIndex);
        }
        
        return moduleRepository.save(module);
    }
    
    @Transactional
    public void deleteModule(Long id) {
        moduleRepository.deleteById(id);
    }
}






