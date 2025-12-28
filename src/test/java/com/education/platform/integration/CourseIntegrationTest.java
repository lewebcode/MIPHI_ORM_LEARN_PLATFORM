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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CourseIntegrationTest {
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private ModuleService moduleService;
    
    @Autowired
    private LessonService lessonService;
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private ModuleRepository moduleRepository;
    
    @Autowired
    private LessonRepository lessonRepository;
    
    private User teacher;
    private Category category;
    
    @BeforeEach
    void setUp() {
        teacher = userService.createUser("John Teacher", "teacher@example.com", User.UserRole.TEACHER);
        category = categoryService.createCategory("Programming", "Programming courses");
    }
    
    @Test
    void testCreateCourse() {
        Course course = courseService.createCourse(
                "Java Basics",
                "Introduction to Java programming",
                category.getId(),
                teacher.getId()
        );
        
        assertNotNull(course.getId());
        assertEquals("Java Basics", course.getTitle());
        assertEquals(category.getId(), course.getCategory().getId());
        assertEquals(teacher.getId(), course.getTeacher().getId());
    }
    
    @Test
    void testCreateCourseWithModules() {
        Course course = courseService.createCourse(
                "Spring Boot Course",
                "Learn Spring Boot",
                category.getId(),
                teacher.getId()
        );
        
        com.education.platform.entity.Module module1 = moduleService.createModule(
                course.getId(),
                "Module 1: Introduction",
                "Introduction to Spring Boot",
                1
        );
        
        com.education.platform.entity.Module module2 = moduleService.createModule(
                course.getId(),
                "Module 2: Advanced",
                "Advanced Spring Boot",
                2
        );
        
        Course savedCourse = courseService.getCourseWithModules(course.getId());
        assertNotNull(savedCourse);
        assertEquals(2, savedCourse.getModules().size());
    }
    
    @Test
    void testCascadeDelete() {
        Course course = courseService.createCourse(
                "Test Course",
                "Test Description",
                category.getId(),
                teacher.getId()
        );
        
        com.education.platform.entity.Module module = moduleService.createModule(
                course.getId(),
                "Test Module",
                "Test Module Description",
                1
        );
        
        Lesson lesson = lessonService.createLesson(
                module.getId(),
                "Test Lesson",
                "Test Content",
                "http://video.url",
                1
        );
        
        Long courseId = course.getId();
        courseService.deleteCourse(courseId);
        
        assertFalse(courseRepository.existsById(courseId));
        assertFalse(moduleRepository.existsById(module.getId()));
        assertFalse(lessonRepository.existsById(lesson.getId()));
    }
    
    @Test
    void testUpdateCourse() {
        Course course = courseService.createCourse(
                "Original Title",
                "Original Description",
                category.getId(),
                teacher.getId()
        );
        
        Course updated = courseService.updateCourse(
                course.getId(),
                "Updated Title",
                "Updated Description",
                null
        );
        
        assertEquals("Updated Title", updated.getTitle());
        assertEquals("Updated Description", updated.getDescription());
    }
    
    @Test
    void testGetCoursesByCategory() {
        Course course1 = courseService.createCourse(
                "Course 1",
                "Description 1",
                category.getId(),
                teacher.getId()
        );
        
        Course course2 = courseService.createCourse(
                "Course 2",
                "Description 2",
                category.getId(),
                teacher.getId()
        );
        
        List<Course> courses = courseService.getCoursesByCategory(category.getId());
        assertEquals(2, courses.size());
    }
}




