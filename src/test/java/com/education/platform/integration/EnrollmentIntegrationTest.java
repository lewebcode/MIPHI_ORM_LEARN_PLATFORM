package com.education.platform.integration;

import com.education.platform.entity.*;
import com.education.platform.repository.*;
import com.education.platform.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EnrollmentIntegrationTest {
    
    @Autowired
    private EnrollmentService enrollmentService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    
    private User teacher;
    private User student;
    private Category category;
    private Course course;
    
    @BeforeEach
    void setUp() {
        teacher = userService.createUser("Teacher", "teacher@example.com", User.UserRole.TEACHER);
        student = userService.createUser("Student", "student@example.com", User.UserRole.STUDENT);
        category = categoryService.createCategory("Test Category", "Test Description");
        course = courseService.createCourse(
                "Test Course",
                "Test Description",
                category.getId(),
                teacher.getId()
        );
    }
    
    @Test
    void testEnrollStudent() {
        Enrollment enrollment = enrollmentService.enrollStudent(course.getId(), student.getId());
        
        assertNotNull(enrollment.getId());
        assertEquals(course.getId(), enrollment.getCourse().getId());
        assertEquals(student.getId(), enrollment.getStudent().getId());
        assertEquals(Enrollment.EnrollmentStatus.ACTIVE, enrollment.getStatus());
        assertNotNull(enrollment.getEnrollDate());
    }
    
    @Test
    void testDuplicateEnrollment() {
        enrollmentService.enrollStudent(course.getId(), student.getId());
        
        assertThrows(IllegalArgumentException.class, () -> {
            enrollmentService.enrollStudent(course.getId(), student.getId());
        });
    }
    
    @Test
    void testGetEnrollmentsByStudent() {
        enrollmentService.enrollStudent(course.getId(), student.getId());
        
        Course course2 = courseService.createCourse(
                "Course 2",
                "Description 2",
                category.getId(),
                teacher.getId()
        );
        enrollmentService.enrollStudent(course2.getId(), student.getId());
        
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudent(student.getId());
        assertEquals(2, enrollments.size());
    }
    
    @Test
    void testGetEnrollmentsByCourse() {
        User student2 = userService.createUser("Student2", "student2@example.com", User.UserRole.STUDENT);
        
        enrollmentService.enrollStudent(course.getId(), student.getId());
        enrollmentService.enrollStudent(course.getId(), student2.getId());
        
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByCourse(course.getId());
        assertEquals(2, enrollments.size());
    }
    
    @Test
    void testUnenrollStudent() {
        Enrollment enrollment = enrollmentService.enrollStudent(course.getId(), student.getId());
        Long enrollmentId = enrollment.getId();
        
        enrollmentService.unenrollStudent(course.getId(), student.getId());
        
        assertFalse(enrollmentRepository.existsById(enrollmentId));
    }
    
    @Test
    void testUpdateEnrollmentStatus() {
        Enrollment enrollment = enrollmentService.enrollStudent(course.getId(), student.getId());
        
        Enrollment updated = enrollmentService.updateEnrollmentStatus(
                enrollment.getId(),
                Enrollment.EnrollmentStatus.COMPLETED
        );
        
        assertEquals(Enrollment.EnrollmentStatus.COMPLETED, updated.getStatus());
    }
}






