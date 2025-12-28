package com.education.platform.controller;

import com.education.platform.dto.CourseDTO;
import com.education.platform.dto.TagDTO;
import com.education.platform.entity.Course;
import com.education.platform.mapper.CourseMapper;
import com.education.platform.mapper.TagMapper;
import com.education.platform.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {
    
    private final CourseService courseService;
    private final CourseMapper courseMapper;
    private final TagMapper tagMapper;
    
    @PostMapping
    public ResponseEntity<CourseDTO> createCourse(@RequestBody CreateCourseRequest request) {
        Course course = courseService.createCourse(
                request.title(),
                request.description(),
                request.categoryId(),
                request.teacherId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(courseMapper.toDTO(course));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<CourseDTO> getCourseById(@PathVariable Long id,
                                                 @RequestParam(required = false) boolean withModules,
                                                 @RequestParam(required = false) boolean fullStructure) {
        Course course;
        if (fullStructure) {
            course = courseService.getCourseWithFullStructure(id);
        } else if (withModules) {
            course = courseService.getCourseWithModules(id);
        } else {
            course = courseService.getCourseById(id)
                    .orElse(null);
        }
        
        if (course == null) {
            return ResponseEntity.notFound().build();
        }
        
        if (withModules || fullStructure) {
            return ResponseEntity.ok(courseMapper.toDTOWithModules(course));
        }
        return ResponseEntity.ok(courseMapper.toDTO(course));
    }
    
    @GetMapping
    public ResponseEntity<List<CourseDTO>> getAllCourses(@RequestParam(required = false) Long categoryId,
                                                       @RequestParam(required = false) Long teacherId) {
        List<Course> courses;
        if (categoryId != null) {
            courses = courseService.getCoursesByCategory(categoryId);
        } else if (teacherId != null) {
            courses = courseService.getCoursesByTeacher(teacherId);
        } else {
            courses = courseService.getAllCourses();
        }
        
        return ResponseEntity.ok(courseMapper.toDTOList(courses));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CourseDTO> updateCourse(@PathVariable Long id, @RequestBody UpdateCourseRequest request) {
        Course course = courseService.updateCourse(id, request.title(), request.description(), request.categoryId());
        return ResponseEntity.ok(courseMapper.toDTO(course));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{courseId}/tags/{tagId}")
    public ResponseEntity<CourseDTO> addTagToCourse(@PathVariable Long courseId, @PathVariable Long tagId) {
        Course course = courseService.addTagToCourse(courseId, tagId);
        return ResponseEntity.ok(courseMapper.toDTO(course));
    }
    
    @DeleteMapping("/{courseId}/tags/{tagId}")
    public ResponseEntity<CourseDTO> removeTagFromCourse(@PathVariable Long courseId, @PathVariable Long tagId) {
        Course course = courseService.removeTagFromCourse(courseId, tagId);
        return ResponseEntity.ok(courseMapper.toDTO(course));
    }
    
    @GetMapping("/{courseId}/tags")
    public ResponseEntity<Set<TagDTO>> getCourseTags(@PathVariable Long courseId) {
        Set<TagDTO> tags = tagMapper.toDTOSet(courseService.getCourseTags(courseId));
        return ResponseEntity.ok(tags);
    }
    
    public record CreateCourseRequest(String title, String description, Long categoryId, Long teacherId) {}
    public record UpdateCourseRequest(String title, String description, Long categoryId) {}
}


