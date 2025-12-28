package com.education.platform.dto;

import com.education.platform.entity.Question;
import java.util.List;

public record QuestionDTO(
        Long id,
        Long quizId,
        String text,
        Question.QuestionType type,
        List<AnswerOptionDTO> options
) {
}

