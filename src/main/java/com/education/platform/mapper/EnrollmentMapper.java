package com.education.platform.mapper;

import com.education.platform.dto.EnrollmentDTO;
import com.education.platform.entity.Enrollment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EnrollmentMapper {
    
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.name")
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseTitle", source = "course.title")
    EnrollmentDTO toDTO(Enrollment enrollment);
    
    List<EnrollmentDTO> toDTOList(List<Enrollment> enrollments);
}





