package com.education.platform.mapper;

import com.education.platform.dto.ModuleDTO;
import com.education.platform.entity.Module;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = {LessonMapper.class})
public interface ModuleMapper {
    
    @Named("toDTO")
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "lessons", ignore = true)
    ModuleDTO toDTO(Module module);
    
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "lessons", source = "lessons")
    ModuleDTO toDTOWithLessons(Module module);
    
    @IterableMapping(qualifiedByName = "toDTO")
    List<ModuleDTO> toDTOList(List<Module> modules);
}



