package com.alps.academic;

import com.alps.academic.dto.AcademicRecordResponse;
import com.alps.academic.dto.SemesterPerformanceDto;
import com.alps.academic.dto.StudentPerformanceResponse;
import com.alps.academic.dto.WeakCourseDto;
import com.alps.common.exception.ResourceNotFoundException;
import com.alps.security.AccessControlService;
import com.alps.student.Student;
import com.alps.student.StudentRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentPerformanceService {

    public static final BigDecimal WEAK_SCORE_THRESHOLD = new BigDecimal("6.50");

    private final StudentRepository studentRepository;
    private final AcademicRecordRepository academicRecordRepository;
    private final AccessControlService accessControlService;

    public StudentPerformanceService(
            StudentRepository studentRepository,
            AcademicRecordRepository academicRecordRepository,
            AccessControlService accessControlService
    ) {
        this.studentRepository = studentRepository;
        this.academicRecordRepository = academicRecordRepository;
        this.accessControlService = accessControlService;
    }

    @Transactional(readOnly = true)
    public StudentPerformanceResponse getStudentPerformance(Long studentId) {
        accessControlService.assertCanReadStudent(studentId);
        return buildPerformanceUnchecked(studentId);
    }

    @Transactional(readOnly = true)
    public StudentPerformanceResponse buildPerformanceUnchecked(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + studentId));
        List<AcademicRecord> records = academicRecordRepository.findAllByStudentIdWithDetails(studentId);

        BigDecimal cumulativeGpa = weightedGpa(records);
        BigDecimal avgScore = average(records.stream().map(AcademicRecord::getScore).toList());
        BigDecimal avgAttendance = average(records.stream().map(AcademicRecord::getAttendanceRate).toList());
        BigDecimal avgStudyHours = average(records.stream().map(AcademicRecord::getStudyHours).toList());
        BigDecimal avgAssignment = average(records.stream().map(AcademicRecord::getAssignmentCompletion).toList());
        int totalCredits = records.stream().mapToInt(r -> r.getCourse().getCredits()).sum();

        Map<Long, List<AcademicRecord>> bySemester = new LinkedHashMap<>();
        for (AcademicRecord ar : records) {
            bySemester.computeIfAbsent(ar.getSemester().getId(), k -> new ArrayList<>()).add(ar);
        }
        List<SemesterPerformanceDto> trends = bySemester.values().stream()
                .map(list -> {
                    Semester sem = list.get(0).getSemester();
                    int semCredits = list.stream().mapToInt(r -> r.getCourse().getCredits()).sum();
                    return new SemesterPerformanceDto(
                            sem.getId(),
                            sem.getCode(),
                            sem.getName(),
                            weightedGpa(list),
                            average(list.stream().map(AcademicRecord::getScore).toList()),
                            average(list.stream().map(AcademicRecord::getAttendanceRate).toList()),
                            average(list.stream().map(AcademicRecord::getStudyHours).toList()),
                            average(list.stream().map(AcademicRecord::getAssignmentCompletion).toList()),
                            list.size(),
                            semCredits
                    );
                })
                .toList();

        List<WeakCourseDto> weakCourses = records.stream()
                .filter(ar -> ar.getScore().compareTo(WEAK_SCORE_THRESHOLD) < 0)
                .map(ar -> new WeakCourseDto(
                        ar.getCourse().getId(),
                        ar.getCourse().getCourseCode(),
                        ar.getCourse().getCourseName(),
                        ar.getSemester().getCode(),
                        ar.getScore(),
                        ar.getGpa()
                ))
                .toList();

        List<AcademicRecordResponse> recordResponses = records.stream().map(AcademicRecordResponse::from).toList();

        return new StudentPerformanceResponse(
                student.getId(),
                student.getStudentCode(),
                student.getFullName(),
                cumulativeGpa,
                avgScore,
                avgAttendance,
                avgStudyHours,
                avgAssignment,
                totalCredits,
                trends,
                weakCourses,
                recordResponses
        );
    }

    public static BigDecimal weightedGpa(List<AcademicRecord> records) {
        if (records == null || records.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal weightedSum = BigDecimal.ZERO;
        int totalCredits = 0;
        for (AcademicRecord ar : records) {
            int credits = ar.getCourse().getCredits();
            weightedSum = weightedSum.add(ar.getGpa().multiply(BigDecimal.valueOf(credits)));
            totalCredits += credits;
        }
        if (totalCredits == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return weightedSum.divide(BigDecimal.valueOf(totalCredits), 2, RoundingMode.HALF_UP);
    }

    public static BigDecimal average(List<BigDecimal> values) {
        if (values == null || values.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
    }
}

