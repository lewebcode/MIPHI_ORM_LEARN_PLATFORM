package com.education.platform.dto;

import java.time.LocalDateTime;

public record CourseReviewDTO(
        Long id,
        Long courseId,
        String courseTitle,
        Long studentId,
        String studentName,
        Integer rating,
        String comment,
        LocalDateTime createdAt
) {
}

