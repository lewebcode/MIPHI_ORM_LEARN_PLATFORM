package com.education.platform.dto;

public record AnswerOptionDTO(
        Long id,
        Long questionId,
        String text,
        Boolean isCorrect
) {
}

