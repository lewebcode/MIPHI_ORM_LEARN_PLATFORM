package com.education.platform.mapper;

import com.education.platform.dto.QuizDTO;
import com.education.platform.entity.Quiz;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = {QuestionMapper.class})
public interface QuizMapper {
    
    @Named("toDTO")
    @Mapping(target = "moduleId", source = "module.id")
    @Mapping(target = "questions", ignore = true)
    QuizDTO toDTO(Quiz quiz);
    
    @Mapping(target = "moduleId", source = "module.id")
    @Mapping(target = "questions", source = "questions")
    QuizDTO toDTOWithQuestions(Quiz quiz);
    
    @IterableMapping(qualifiedByName = "toDTO")
    List<QuizDTO> toDTOList(List<Quiz> quizzes);
}



