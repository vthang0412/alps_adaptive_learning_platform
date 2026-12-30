package com.alps.student.dto;

import com.alps.student.Student;
import java.time.Instant;

public record StudentResponse(
        Long id,
        Long userId,
        String username,
        String email,
        String status,
        String studentCode,
        String fullName,
        String major,
        Integer enrollmentYear,
        String phone,
        Long advisorId,
        String advisorName,
        Instant createdAt,
        Instant updatedAt
) {
    public static StudentResponse from(Student s) {
        return new StudentResponse(
                s.getId(),
                s.getUser().getId(),
                s.getUser().getUsername(),
                s.getUser().getEmail(),
                s.getUser().getStatus().name(),
                s.getStudentCode(),
                s.getFullName(),
                s.getMajor(),
                s.getEnrollmentYear(),
                s.getPhone(),
                s.getCurrentAdvisor() != null ? s.getCurrentAdvisor().getId() : null,
                s.getCurrentAdvisor() != null ? s.getCurrentAdvisor().getFullName() : null,
                s.getCreatedAt(),
                s.getUpdatedAt()
        );
    }
}

