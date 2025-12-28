package com.education.platform.mapper;

import com.education.platform.dto.AssignmentDTO;
import com.education.platform.entity.Assignment;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = {SubmissionMapper.class})
public interface AssignmentMapper {
    
    @Named("toDTO")
    @Mapping(target = "lessonId", source = "lesson.id")
    @Mapping(target = "submissions", ignore = true)
    AssignmentDTO toDTO(Assignment assignment);
    
    @Mapping(target = "lessonId", source = "lesson.id")
    @Mapping(target = "submissions", source = "submissions")
    AssignmentDTO toDTOWithSubmissions(Assignment assignment);
    
    @IterableMapping(qualifiedByName = "toDTO")
    List<AssignmentDTO> toDTOList(List<Assignment> assignments);
}



