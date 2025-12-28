package com.education.platform.service;

import com.education.platform.entity.Assignment;
import com.education.platform.entity.Lesson;
import com.education.platform.repository.AssignmentRepository;
import com.education.platform.repository.LessonRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {
    
    private final AssignmentRepository assignmentRepository;
    private final LessonRepository lessonRepository;
    
    @Transactional
    public Assignment createAssignment(Long lessonId, String title, String description, 
                                       LocalDateTime dueDate, Integer maxScore) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found with id: " + lessonId));
        
        Assignment assignment = new Assignment();
        assignment.setLesson(lesson);
        assignment.setTitle(title);
        assignment.setDescription(description);
        assignment.setDueDate(dueDate);
        assignment.setMaxScore(maxScore);
        
        return assignmentRepository.save(assignment);
    }
    
    public List<Assignment> getAssignmentsByLesson(Long lessonId) {
        return assignmentRepository.findByLessonId(lessonId);
    }
    
    public Assignment getAssignmentById(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found with id: " + id));
    }
    
    public Assignment getAssignmentWithSubmissions(Long id) {
        return assignmentRepository.findByIdWithSubmissions(id);
    }
    
    @Transactional
    public Assignment updateAssignment(Long id, String title, String description, 
                                      LocalDateTime dueDate, Integer maxScore) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found"));
        
        if (title != null) {
            assignment.setTitle(title);
        }
        if (description != null) {
            assignment.setDescription(description);
        }
        if (dueDate != null) {
            assignment.setDueDate(dueDate);
        }
        if (maxScore != null) {
            assignment.setMaxScore(maxScore);
        }
        
        return assignmentRepository.save(assignment);
    }
    
    @Transactional
    public void deleteAssignment(Long id) {
        assignmentRepository.deleteById(id);
    }
}






