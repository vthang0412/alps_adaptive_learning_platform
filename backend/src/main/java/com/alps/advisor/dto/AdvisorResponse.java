package com.alps.advisor.dto;

import com.alps.advisor.Advisor;
import java.time.Instant;

public record AdvisorResponse(
        Long id,
        Long userId,
        String username,
        String email,
        String status,
        String advisorCode,
        String fullName,
        String department,
        String phone,
        long assignedStudentCount,
        Instant createdAt,
        Instant updatedAt
) {
    public static AdvisorResponse from(Advisor a, long assignedStudentCount) {
        return new AdvisorResponse(
                a.getId(),
                a.getUser().getId(),
                a.getUser().getUsername(),
                a.getUser().getEmail(),
                a.getUser().getStatus().name(),
                a.getAdvisorCode(),
                a.getFullName(),
                a.getDepartment(),
                a.getPhone(),
                assignedStudentCount,
                a.getCreatedAt(),
                a.getUpdatedAt()
        );
    }
}

