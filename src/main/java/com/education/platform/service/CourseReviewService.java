package com.education.platform.service;

import com.education.platform.entity.CourseReview;
import com.education.platform.entity.Course;
import com.education.platform.entity.User;
import com.education.platform.repository.CourseReviewRepository;
import com.education.platform.repository.CourseRepository;
import com.education.platform.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseReviewService {
    
    private final CourseReviewRepository courseReviewRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public CourseReview createReview(Long courseId, Long studentId, Integer rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        
        if (courseReviewRepository.findByStudentIdAndCourseId(studentId, courseId).isPresent()) {
            throw new IllegalArgumentException("Student has already reviewed this course");
        }
        
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with id: " + courseId));
        
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with id: " + studentId));
        
        CourseReview review = new CourseReview();
        review.setCourse(course);
        review.setStudent(student);
        review.setRating(rating);
        review.setComment(comment);
        review.setCreatedAt(LocalDateTime.now());
        
        return courseReviewRepository.save(review);
    }
    
    public List<CourseReview> getReviewsByCourse(Long courseId) {
        return courseReviewRepository.findByCourseId(courseId);
    }
    
    public List<CourseReview> getReviewsByStudent(Long studentId) {
        return courseReviewRepository.findByStudentId(studentId);
    }
    
    @Transactional
    public CourseReview updateReview(Long reviewId, Integer rating, String comment) {
        CourseReview review = courseReviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found"));
        
        if (rating != null) {
            if (rating < 1 || rating > 5) {
                throw new IllegalArgumentException("Rating must be between 1 and 5");
            }
            review.setRating(rating);
        }
        if (comment != null) {
            review.setComment(comment);
        }
        
        return courseReviewRepository.save(review);
    }
    
    @Transactional
    public void deleteReview(Long id) {
        courseReviewRepository.deleteById(id);
    }
}






