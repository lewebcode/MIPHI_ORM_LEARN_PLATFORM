package com.education.platform.dto;

public record LessonDTO(
        Long id,
        Long moduleId,
        String title,
        String content,
        String videoUrl,
        Integer orderIndex
) {
}

