package com.alps.academic.dto;

import com.alps.academic.Course;
import java.time.Instant;

public record CourseResponse(
        Long id,
        String courseCode,
        String courseName,
        Integer credits,
        String department,
        String description,
        Instant createdAt,
        Instant updatedAt
) {
    public static CourseResponse from(Course c) {
        return new CourseResponse(
                c.getId(), c.getCourseCode(), c.getCourseName(), c.getCredits(),
                c.getDepartment(), c.getDescription(), c.getCreatedAt(), c.getUpdatedAt()
        );
    }
}

