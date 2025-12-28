package com.education.platform.dto;

import com.education.platform.entity.Enrollment;
import java.time.LocalDateTime;

public record EnrollmentDTO(
        Long id,
        Long studentId,
        String studentName,
        Long courseId,
        String courseTitle,
        LocalDateTime enrollDate,
        Enrollment.EnrollmentStatus status
) {
}

