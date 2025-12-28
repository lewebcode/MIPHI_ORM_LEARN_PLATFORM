package com.education.platform.mapper;

import com.education.platform.dto.CourseDTO;
import com.education.platform.entity.Course;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = {ModuleMapper.class})
public interface CourseMapper {
    
    @Named("toDTO")
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(target = "teacherName", source = "teacher.name")
    @Mapping(target = "modules", ignore = true)
    CourseDTO toDTO(Course course);
    
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(target = "teacherName", source = "teacher.name")
    @Mapping(target = "modules", source = "modules")
    CourseDTO toDTOWithModules(Course course);
    
    @IterableMapping(qualifiedByName = "toDTO")
    List<CourseDTO> toDTOList(List<Course> courses);
}

