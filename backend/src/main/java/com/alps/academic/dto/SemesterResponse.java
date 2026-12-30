package com.alps.academic.dto;

import com.alps.academic.Semester;
import java.time.Instant;
import java.time.LocalDate;

public record SemesterResponse(
        Long id,
        String code,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        boolean isCurrent,
        Instant createdAt
) {
    public static SemesterResponse from(Semester s) {
        return new SemesterResponse(s.getId(), s.getCode(), s.getName(), s.getStartDate(), s.getEndDate(), s.isCurrent(), s.getCreatedAt());
    }
}

