package com.education.platform.controller;

import com.education.platform.dto.EnrollmentDTO;
import com.education.platform.entity.Enrollment;
import com.education.platform.mapper.EnrollmentMapper;
import com.education.platform.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {
    
    private final EnrollmentService enrollmentService;
    private final EnrollmentMapper enrollmentMapper;
    
    @PostMapping
    public ResponseEntity<EnrollmentDTO> enrollStudent(@RequestBody EnrollRequest request) {
        Enrollment enrollment = enrollmentService.enrollStudent(request.courseId(), request.studentId());
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentMapper.toDTO(enrollment));
    }
    
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<EnrollmentDTO>> getEnrollmentsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(enrollmentMapper.toDTOList(enrollmentService.getEnrollmentsByStudent(studentId)));
    }
    
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<EnrollmentDTO>> getEnrollmentsByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(enrollmentMapper.toDTOList(enrollmentService.getEnrollmentsByCourse(courseId)));
    }
    
    @DeleteMapping
    public ResponseEntity<Void> unenrollStudent(@RequestParam Long courseId, @RequestParam Long studentId) {
        enrollmentService.unenrollStudent(courseId, studentId);
        return ResponseEntity.noContent().build();
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<EnrollmentDTO> updateStatus(@PathVariable Long id, 
                                                   @RequestBody UpdateStatusRequest request) {
        Enrollment enrollment = enrollmentService.updateEnrollmentStatus(id, request.status());
        return ResponseEntity.ok(enrollmentMapper.toDTO(enrollment));
    }
    
    public record EnrollRequest(Long courseId, Long studentId) {}
    public record UpdateStatusRequest(Enrollment.EnrollmentStatus status) {}
}


