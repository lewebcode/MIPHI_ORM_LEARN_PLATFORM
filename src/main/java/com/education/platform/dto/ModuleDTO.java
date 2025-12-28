package com.education.platform.dto;

import java.util.List;

public record ModuleDTO(
        Long id,
        Long courseId,
        String title,
        String description,
        Integer orderIndex,
        List<LessonDTO> lessons
) {
}

