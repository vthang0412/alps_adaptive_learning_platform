package com.alps.ai.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public record AiFeaturesDto(
        @DecimalMin("0.00") @DecimalMax("4.00")
        BigDecimal gpa,
        @DecimalMin("0.00") @DecimalMax("100.00")
        BigDecimal attendanceRate,
        @DecimalMin("0.00")
        BigDecimal studyHours,
        @DecimalMin("0.00") @DecimalMax("100.00")
        BigDecimal assignmentCompletion,
        @Min(0)
        Integer lmsActivity
) {
    public Map<String, Object> toSnakeCaseMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("gpa", gpa != null ? gpa.doubleValue() : 0.0);
        map.put("attendance_rate", attendanceRate != null ? attendanceRate.doubleValue() : 0.0);
        map.put("study_hours", studyHours != null ? studyHours.doubleValue() : 0.0);
        map.put("assignment_completion", assignmentCompletion != null ? assignmentCompletion.doubleValue() : 0.0);
        map.put("lms_activity", lmsActivity != null ? lmsActivity : 0);
        return map;
    }
}

