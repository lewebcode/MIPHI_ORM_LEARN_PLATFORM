package com.education.platform.mapper;

import com.education.platform.dto.SubmissionDTO;
import com.education.platform.entity.Submission;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SubmissionMapper {
    
    @Mapping(target = "assignmentId", source = "assignment.id")
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.name")
    SubmissionDTO toDTO(Submission submission);
    
    List<SubmissionDTO> toDTOList(List<Submission> submissions);
}





