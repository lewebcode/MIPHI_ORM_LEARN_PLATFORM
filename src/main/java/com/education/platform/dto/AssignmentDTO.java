package com.education.platform.dto;

import java.time.LocalDateTime;
import java.util.List;

public record AssignmentDTO(
        Long id,
        Long lessonId,
        String title,
        String description,
        LocalDateTime dueDate,
        Integer maxScore,
        List<SubmissionDTO> submissions
) {
}

