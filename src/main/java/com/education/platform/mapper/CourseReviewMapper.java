package com.education.platform.mapper;

import com.education.platform.dto.CourseReviewDTO;
import com.education.platform.entity.CourseReview;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CourseReviewMapper {
    
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseTitle", source = "course.title")
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.name")
    CourseReviewDTO toDTO(CourseReview review);
    
    List<CourseReviewDTO> toDTOList(List<CourseReview> reviews);
}





