package com.education.platform.service;

import com.education.platform.entity.Course;
import com.education.platform.entity.Category;
import com.education.platform.entity.User;
import com.education.platform.exception.EntityNotFoundException;
import com.education.platform.repository.CourseRepository;
import com.education.platform.repository.CategoryRepository;
import com.education.platform.repository.UserRepository;
import com.education.platform.repository.ModuleRepository;
import com.education.platform.repository.EnrollmentRepository;
import com.education.platform.repository.CourseReviewRepository;
import com.education.platform.repository.TagRepository;
import com.education.platform.entity.Tag;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CourseService {
    
    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ModuleRepository moduleRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseReviewRepository courseReviewRepository;
    private final TagRepository tagRepository;
    
    @Transactional
    public Course createCourse(String title, String description, Long categoryId, Long teacherId) {
        final User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new IllegalArgumentException("Teacher not found with id: " + teacherId));
        
        if (teacher.getRole() != User.UserRole.TEACHER && teacher.getRole() != User.UserRole.ADMIN) {
            throw new IllegalArgumentException("User is not a teacher");
        }
        
        final Category category = categoryId != null 
                ? categoryRepository.findById(categoryId)
                        .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + categoryId))
                : null;
        
        Course course = new Course();
        course.setTitle(title);
        course.setDescription(description);
        course.setCategory(category);
        course.setTeacher(teacher);
        
        return courseRepository.save(course);
    }
    
    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }
    
    public Course getCourseWithModules(Long id) {
        return courseRepository.findByIdWithModules(id);
    }
    
    @Transactional
    public Course getCourseWithFullStructure(Long id) {
        Course course = courseRepository.findByIdWithModules(id);
        if (course == null) {
            return null;
        }
        
        // Загружаем уроки для всех модулей курса отдельным запросом
        // Это решает проблему MultipleBagFetchException
        List<com.education.platform.entity.Module> modulesWithLessons = 
                moduleRepository.findByCourseIdWithLessons(id);
        
        // Обновляем список модулей в курсе, чтобы уроки были загружены
        course.setModules(modulesWithLessons);
        
        return course;
    }
    
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }
    
    public List<Course> getCoursesByCategory(Long categoryId) {
        return courseRepository.findByCategoryId(categoryId);
    }
    
    public List<Course> getCoursesByTeacher(Long teacherId) {
        return courseRepository.findByTeacherId(teacherId);
    }
    
    @Transactional
    public Course updateCourse(Long id, String title, String description, Long categoryId) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with id: " + id));
        
        if (title != null) {
            course.setTitle(title);
        }
        if (description != null) {
            course.setDescription(description);
        }
        if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + categoryId));
            course.setCategory(category);
        }
        
        return courseRepository.save(course);
    }
    
    @Transactional
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new EntityNotFoundException("Course not found with id: " + id);
        }
        
        // Проверяем, есть ли записи студентов на курс
        List<com.education.platform.entity.Enrollment> enrollments = enrollmentRepository.findByCourseId(id);
        if (!enrollments.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot delete course: Course has " + enrollments.size() + 
                    " student enrollment(s). Please remove enrollments first."
            );
        }
        
        // Проверяем, есть ли отзывы о курсе
        List<com.education.platform.entity.CourseReview> reviews = courseReviewRepository.findByCourseId(id);
        if (!reviews.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot delete course: Course has " + reviews.size() + 
                    " review(s). Please remove reviews first."
            );
        }
        
        // Модули удалятся каскадно (CascadeType.ALL, orphanRemoval = true)
        courseRepository.deleteById(id);
    }
    
    @Transactional
    public Course addTagToCourse(Long courseId, Long tagId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with id: " + courseId));
        
        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new IllegalArgumentException("Tag not found with id: " + tagId));
        
        if (course.getTags() == null) {
            course.setTags(new HashSet<>());
        }
        course.getTags().add(tag);
        
        return courseRepository.save(course);
    }
    
    @Transactional
    public Course removeTagFromCourse(Long courseId, Long tagId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with id: " + courseId));
        
        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new IllegalArgumentException("Tag not found with id: " + tagId));
        
        if (course.getTags() != null) {
            course.getTags().remove(tag);
        }
        
        return courseRepository.save(course);
    }
    
    public Set<Tag> getCourseTags(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with id: " + courseId));
        
        return course.getTags() != null ? course.getTags() : new HashSet<>();
    }
}





