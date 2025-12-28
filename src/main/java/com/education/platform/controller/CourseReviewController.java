package com.education.platform.controller;

import com.education.platform.dto.CourseReviewDTO;
import com.education.platform.mapper.CourseReviewMapper;
import com.education.platform.service.CourseReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class CourseReviewController {
    
    private final CourseReviewService courseReviewService;
    private final CourseReviewMapper courseReviewMapper;
    
    @PostMapping
    public ResponseEntity<CourseReviewDTO> createReview(@RequestBody CreateReviewRequest request) {
        var review = courseReviewService.createReview(
                request.courseId(),
                request.studentId(),
                request.rating(),
                request.comment()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(courseReviewMapper.toDTO(review));
    }
    
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<CourseReviewDTO>> getReviewsByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(courseReviewMapper.toDTOList(courseReviewService.getReviewsByCourse(courseId)));
    }
    
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<CourseReviewDTO>> getReviewsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(courseReviewMapper.toDTOList(courseReviewService.getReviewsByStudent(studentId)));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CourseReviewDTO> updateReview(@PathVariable Long id, 
                                                      @RequestBody UpdateReviewRequest request) {
        var review = courseReviewService.updateReview(id, request.rating(), request.comment());
        return ResponseEntity.ok(courseReviewMapper.toDTO(review));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        courseReviewService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }
    
    public record CreateReviewRequest(Long courseId, Long studentId, Integer rating, String comment) {}
    public record UpdateReviewRequest(Integer rating, String comment) {}
}


