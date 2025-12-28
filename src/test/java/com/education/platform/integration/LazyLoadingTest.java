package com.education.platform.integration;

import com.education.platform.entity.*;
import com.education.platform.repository.*;
import com.education.platform.service.*;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class LazyLoadingTest {
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private ModuleService moduleService;
    
    @Autowired
    private CourseRepository courseRepository;
    
    private User teacher;
    private Category category;
    private Course course;
    
    @BeforeEach
    @Transactional
    void setUp() {
        teacher = userService.createUser("Teacher", "teacher@example.com", User.UserRole.TEACHER);
        category = categoryService.createCategory("Test Category", "Test Description");
        course = courseService.createCourse(
                "Test Course",
                "Test Description",
                category.getId(),
                teacher.getId()
        );
        moduleService.createModule(
                course.getId(),
                "Module 1",
                "Description",
                1
        );
    }
    
    @Test
    void testLazyLoadingException() {
        // Load course without modules (outside transaction)
        Course loadedCourse = courseRepository.findById(course.getId()).orElse(null);
        assertNotNull(loadedCourse);
        
        // Try to access lazy-loaded collection outside transaction
        // This should throw LazyInitializationException
        assertThrows(LazyInitializationException.class, () -> {
            int size = loadedCourse.getModules().size();
        });
    }
    
    @Test
    @Transactional
    void testLazyLoadingInsideTransaction() {
        // Load course inside transaction
        Course loadedCourse = courseRepository.findById(course.getId()).orElse(null);
        assertNotNull(loadedCourse);
        
        // Access lazy-loaded collection inside transaction - should work
        assertDoesNotThrow(() -> {
            int size = loadedCourse.getModules().size();
            assertEquals(1, size);
        });
    }
    
    @Test
    void testEagerFetchWithQuery() {
        // Use method that fetches with JOIN FETCH
        Course courseWithModules = courseService.getCourseWithModules(course.getId());
        assertNotNull(courseWithModules);
        
        // Should be able to access modules even outside transaction
        assertDoesNotThrow(() -> {
            int size = courseWithModules.getModules().size();
            assertEquals(1, size);
        });
    }
}






