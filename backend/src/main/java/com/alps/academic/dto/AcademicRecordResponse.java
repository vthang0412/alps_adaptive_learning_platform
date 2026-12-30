package com.alps.academic.dto;

import com.alps.academic.AcademicRecord;
import java.math.BigDecimal;
import java.time.Instant;

public record AcademicRecordResponse(
        Long id,
        Long studentId,
        String studentCode,
        Long courseId,
        String courseCode,
        String courseName,
        Integer credits,
        Long semesterId,
        String semesterCode,
        String semesterName,
        BigDecimal score,
        BigDecimal gpa,
        BigDecimal attendanceRate,
        BigDecimal studyHours,
        BigDecimal assignmentCompletion,
        Instant recordedAt,
        Instant updatedAt
) {
    public static AcademicRecordResponse from(AcademicRecord ar) {
        return new AcademicRecordResponse(
                ar.getId(),
                ar.getStudent().getId(),
                ar.getStudent().getStudentCode(),
                ar.getCourse().getId(),
                ar.getCourse().getCourseCode(),
                ar.getCourse().getCourseName(),
                ar.getCourse().getCredits(),
                ar.getSemester().getId(),
                ar.getSemester().getCode(),
                ar.getSemester().getName(),
                ar.getScore(),
                ar.getGpa(),
                ar.getAttendanceRate(),
                ar.getStudyHours(),
                ar.getAssignmentCompletion(),
                ar.getRecordedAt(),
                ar.getUpdatedAt()
        );
    }
}

