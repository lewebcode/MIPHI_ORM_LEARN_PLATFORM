package com.education.platform.mapper;

import com.education.platform.dto.QuestionDTO;
import com.education.platform.entity.Question;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = {AnswerOptionMapper.class})
public interface QuestionMapper {
    
    @Named("toDTO")
    @Mapping(target = "quizId", source = "quiz.id")
    @Mapping(target = "options", ignore = true)
    QuestionDTO toDTO(Question question);
    
    @Mapping(target = "quizId", source = "quiz.id")
    @Mapping(target = "options", source = "options")
    QuestionDTO toDTOWithOptions(Question question);
    
    @IterableMapping(qualifiedByName = "toDTO")
    List<QuestionDTO> toDTOList(List<Question> questions);
}



