package com.alps.advisor.dto;

import com.alps.advisor.AdvisorStudent;
import java.time.Instant;

public record AdvisorAssignmentResponse(
        Long id,
        Long advisorId,
        String advisorCode,
        String advisorName,
        Long studentId,
        String studentCode,
        String studentName,
        boolean active,
        String notes,
        Instant assignedAt,
        Instant unassignedAt
) {
    public static AdvisorAssignmentResponse from(AdvisorStudent as) {
        return new AdvisorAssignmentResponse(
                as.getId(),
                as.getAdvisor().getId(),
                as.getAdvisor().getAdvisorCode(),
                as.getAdvisor().getFullName(),
                as.getStudent().getId(),
                as.getStudent().getStudentCode(),
                as.getStudent().getFullName(),
                as.isActive(),
                as.getNotes(),
                as.getAssignedAt(),
                as.getUnassignedAt()
        );
    }
}

