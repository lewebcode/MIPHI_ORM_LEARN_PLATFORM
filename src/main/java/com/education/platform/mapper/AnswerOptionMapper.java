package com.education.platform.mapper;

import com.education.platform.dto.AnswerOptionDTO;
import com.education.platform.entity.AnswerOption;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AnswerOptionMapper {
    
    @Mapping(target = "questionId", source = "question.id")
    AnswerOptionDTO toDTO(AnswerOption option);
    
    List<AnswerOptionDTO> toDTOList(List<AnswerOption> options);
}





