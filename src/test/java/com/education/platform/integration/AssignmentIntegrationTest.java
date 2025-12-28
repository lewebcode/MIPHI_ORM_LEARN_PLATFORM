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

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AssignmentIntegrationTest {
    
    @Autowired
    private AssignmentService assignmentService;
    
    @Autowired
    private SubmissionService submissionService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private ModuleService moduleService;
    
    @Autowired
    private LessonService lessonService;
    
    @Autowired
    private SubmissionRepository submissionRepository;
    
    private User teacher;
    private User student;
    private Category category;
    private Course course;
    private com.education.platform.entity.Module module;
    private Lesson lesson;
    private Assignment assignment;
    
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
        module = moduleService.createModule(
                course.getId(),
                "Test Module",
                "Test Module Description",
                1
        );
        lesson = lessonService.createLesson(
                module.getId(),
                "Test Lesson",
                "Test Content",
                "http://video.url",
                1
        );
        assignment = assignmentService.createAssignment(
                lesson.getId(),
                "Test Assignment",
                "Complete this assignment",
                LocalDateTime.now().plusDays(7),
                100
        );
    }
    
    @Test
    void testCreateAssignment() {
        assertNotNull(assignment.getId());
        assertEquals("Test Assignment", assignment.getTitle());
        assertEquals(lesson.getId(), assignment.getLesson().getId());
        assertEquals(100, assignment.getMaxScore());
    }
    
    @Test
    void testSubmitAssignment() {
        Submission submission = submissionService.submitAssignment(
                assignment.getId(),
                student.getId(),
                "My solution to the assignment"
        );
        
        assertNotNull(submission.getId());
        assertEquals(assignment.getId(), submission.getAssignment().getId());
        assertEquals(student.getId(), submission.getStudent().getId());
        assertEquals("My solution to the assignment", submission.getContent());
        assertNotNull(submission.getSubmittedAt());
    }
    
    @Test
    void testDuplicateSubmission() {
        submissionService.submitAssignment(
                assignment.getId(),
                student.getId(),
                "First submission"
        );
        
        assertThrows(IllegalArgumentException.class, () -> {
            submissionService.submitAssignment(
                    assignment.getId(),
                    student.getId(),
                    "Second submission"
            );
        });
    }
    
    @Test
    void testGradeSubmission() {
        Submission submission = submissionService.submitAssignment(
                assignment.getId(),
                student.getId(),
                "My solution"
        );
        
        Submission graded = submissionService.gradeSubmission(
                submission.getId(),
                85,
                "Good work!"
        );
        
        assertEquals(85, graded.getScore());
        assertEquals("Good work!", graded.getFeedback());
    }
    
    @Test
    void testGetSubmissionsByAssignment() {
        User student2 = userService.createUser("Student2", "student2@example.com", User.UserRole.STUDENT);
        
        submissionService.submitAssignment(assignment.getId(), student.getId(), "Solution 1");
        submissionService.submitAssignment(assignment.getId(), student2.getId(), "Solution 2");
        
        List<Submission> submissions = submissionService.getSubmissionsByAssignment(assignment.getId());
        assertEquals(2, submissions.size());
    }
    
    @Test
    void testGetSubmissionsByStudent() {
        Lesson lesson2 = lessonService.createLesson(
                module.getId(),
                "Lesson 2",
                "Content 2",
                null,
                2
        );
        Assignment assignment2 = assignmentService.createAssignment(
                lesson2.getId(),
                "Assignment 2",
                "Description 2",
                LocalDateTime.now().plusDays(7),
                100
        );
        
        submissionService.submitAssignment(assignment.getId(), student.getId(), "Solution 1");
        submissionService.submitAssignment(assignment2.getId(), student.getId(), "Solution 2");
        
        List<Submission> submissions = submissionService.getSubmissionsByStudent(student.getId());
        assertEquals(2, submissions.size());
    }
}




