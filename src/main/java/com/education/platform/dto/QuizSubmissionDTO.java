package com.education.platform.dto;

import java.time.LocalDateTime;

public record QuizSubmissionDTO(
        Long id,
        Long quizId,
        String quizTitle,
        Long studentId,
        String studentName,
        Integer score,
        LocalDateTime takenAt
) {
}

