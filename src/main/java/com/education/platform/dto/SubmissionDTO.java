package com.education.platform.dto;

import java.time.LocalDateTime;

public record SubmissionDTO(
        Long id,
        Long assignmentId,
        Long studentId,
        String studentName,
        LocalDateTime submittedAt,
        String content,
        Integer score,
        String feedback
) {
}

