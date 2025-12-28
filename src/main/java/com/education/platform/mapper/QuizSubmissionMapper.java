package com.education.platform.mapper;

import com.education.platform.dto.QuizSubmissionDTO;
import com.education.platform.entity.QuizSubmission;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface QuizSubmissionMapper {
    
    @Mapping(target = "quizId", source = "quiz.id")
    @Mapping(target = "quizTitle", source = "quiz.title")
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.name")
    QuizSubmissionDTO toDTO(QuizSubmission submission);
    
    List<QuizSubmissionDTO> toDTOList(List<QuizSubmission> submissions);
}





