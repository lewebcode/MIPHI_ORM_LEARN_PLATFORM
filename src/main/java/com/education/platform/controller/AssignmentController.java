package com.education.platform.controller;

import com.education.platform.dto.AssignmentDTO;
import com.education.platform.dto.SubmissionDTO;
import com.education.platform.mapper.AssignmentMapper;
import com.education.platform.mapper.SubmissionMapper;
import com.education.platform.service.AssignmentService;
import com.education.platform.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class AssignmentController {
    
    private final AssignmentService assignmentService;
    private final SubmissionService submissionService;
    private final AssignmentMapper assignmentMapper;
    private final SubmissionMapper submissionMapper;
    
    @PostMapping
    public ResponseEntity<AssignmentDTO> createAssignment(@RequestBody CreateAssignmentRequest request) {
        var assignment = assignmentService.createAssignment(
                request.lessonId(),
                request.title(),
                request.description(),
                request.dueDate(),
                request.maxScore()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(assignmentMapper.toDTO(assignment));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<AssignmentDTO> getAssignmentById(@PathVariable Long id,
                                                         @RequestParam(required = false) boolean withSubmissions) {
        var assignment = withSubmissions 
                ? assignmentService.getAssignmentWithSubmissions(id)
                : assignmentService.getAssignmentById(id);
        
        if (assignment == null) {
            return ResponseEntity.notFound().build();
        }
        
        if (withSubmissions) {
            return ResponseEntity.ok(assignmentMapper.toDTOWithSubmissions(assignment));
        }
        return ResponseEntity.ok(assignmentMapper.toDTO(assignment));
    }
    
    @GetMapping("/lesson/{lessonId}")
    public ResponseEntity<List<AssignmentDTO>> getAssignmentsByLesson(@PathVariable Long lessonId) {
        return ResponseEntity.ok(assignmentMapper.toDTOList(assignmentService.getAssignmentsByLesson(lessonId)));
    }
    
    @PostMapping("/{id}/submit")
    public ResponseEntity<SubmissionDTO> submitAssignment(@PathVariable Long id, 
                                                        @RequestBody SubmitRequest request) {
        var submission = submissionService.submitAssignment(id, request.studentId(), request.content());
        return ResponseEntity.status(HttpStatus.CREATED).body(submissionMapper.toDTO(submission));
    }
    
    @GetMapping("/{id}/submissions")
    public ResponseEntity<List<SubmissionDTO>> getSubmissionsByAssignment(@PathVariable Long id) {
        return ResponseEntity.ok(submissionMapper.toDTOList(submissionService.getSubmissionsByAssignment(id)));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<AssignmentDTO> updateAssignment(@PathVariable Long id,
                                                         @RequestBody UpdateAssignmentRequest request) {
        var assignment = assignmentService.updateAssignment(
                id,
                request.title(),
                request.description(),
                request.dueDate(),
                request.maxScore()
        );
        return ResponseEntity.ok(assignmentMapper.toDTO(assignment));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAssignment(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return ResponseEntity.noContent().build();
    }
    
    @PutMapping("/submissions/{submissionId}/grade")
    public ResponseEntity<SubmissionDTO> gradeSubmission(@PathVariable Long submissionId,
                                                      @RequestBody GradeRequest request) {
        var submission = submissionService.gradeSubmission(
                submissionId,
                request.score(),
                request.feedback()
        );
        return ResponseEntity.ok(submissionMapper.toDTO(submission));
    }
    
    @GetMapping("/submissions/{submissionId}")
    public ResponseEntity<SubmissionDTO> getSubmissionById(@PathVariable Long submissionId) {
        var submission = submissionService.getSubmissionById(submissionId);
        return ResponseEntity.ok(submissionMapper.toDTO(submission));
    }
    
    @DeleteMapping("/submissions/{submissionId}")
    public ResponseEntity<Void> deleteSubmission(@PathVariable Long submissionId) {
        submissionService.deleteSubmission(submissionId);
        return ResponseEntity.noContent().build();
    }
    
    public record CreateAssignmentRequest(Long lessonId, String title, String description, 
                                         LocalDateTime dueDate, Integer maxScore) {}
    public record UpdateAssignmentRequest(String title, String description, 
                                         LocalDateTime dueDate, Integer maxScore) {}
    public record SubmitRequest(Long studentId, String content) {}
    public record GradeRequest(Integer score, String feedback) {}
}


