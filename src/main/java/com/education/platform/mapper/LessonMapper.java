package com.education.platform.mapper;

import com.education.platform.dto.LessonDTO;
import com.education.platform.entity.Lesson;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LessonMapper {
    
    @Mapping(target = "moduleId", source = "module.id")
    LessonDTO toDTO(Lesson lesson);
    
    List<LessonDTO> toDTOList(List<Lesson> lessons);
}





