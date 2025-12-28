package com.education.platform.dto;

import java.util.List;

public record QuizDTO(
        Long id,
        Long moduleId,
        String title,
        String description,
        Integer timeLimit,
        List<QuestionDTO> questions
) {
}

