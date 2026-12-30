package com.alps.academic.dto;

import java.math.BigDecimal;

public record WeakCourseDto(
        Long courseId,
        String courseCode,
        String courseName,
        String semesterCode,
        BigDecimal score,
        BigDecimal gpa
) {
}

