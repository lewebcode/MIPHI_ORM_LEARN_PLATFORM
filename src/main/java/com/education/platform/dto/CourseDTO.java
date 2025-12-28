package com.education.platform.dto;

import java.time.LocalDate;
import java.util.List;

public record CourseDTO(
        Long id,
        String title,
        String description,
        Long categoryId,
        String categoryName,
        Long teacherId,
        String teacherName,
        Integer duration,
        LocalDate startDate,
        List<ModuleDTO> modules
) {
}

