package com.alps.prediction;

import com.alps.academic.AcademicRecord;
import com.alps.academic.AcademicRecordRepository;
import com.alps.academic.StudentPerformanceService;
import com.alps.ai.dto.AiFeaturesDto;
import com.alps.common.exception.BusinessValidationException;
import com.alps.lms.LearningActivity;
import com.alps.lms.LearningActivityRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentFeatureAggregator {

    private final AcademicRecordRepository academicRecordRepository;
    private final LearningActivityRepository learningActivityRepository;

    public StudentFeatureAggregator(
            AcademicRecordRepository academicRecordRepository,
            LearningActivityRepository learningActivityRepository
    ) {
        this.academicRecordRepository = academicRecordRepository;
        this.learningActivityRepository = learningActivityRepository;
    }

    @Transactional(readOnly = true)
    public AiFeaturesDto aggregate(Long studentId) {
        List<AcademicRecord> allRecords = academicRecordRepository.findAllByStudentIdWithDetails(studentId);
        if (allRecords.isEmpty()) {
            throw new BusinessValidationException("Sinh viên chưa có dữ liệu học tập để thực hiện dự đoán");
        }

        // Prefer is_current = true semester if the student has records there; otherwise use most recent semester
        List<AcademicRecord> selected = allRecords.stream()
                .filter(ar -> ar.getSemester().isCurrent())
                .toList();
        if (selected.isEmpty()) {
            LocalDate latestStart = allRecords.stream()
                    .map(ar -> ar.getSemester().getStartDate())
                    .max(Comparator.naturalOrder())
                    .orElseThrow();
            selected = allRecords.stream()
                    .filter(ar -> ar.getSemester().getStartDate().equals(latestStart))
                    .toList();
        }

        BigDecimal gpa = StudentPerformanceService.weightedGpa(selected);
        BigDecimal attendanceRate = StudentPerformanceService.average(
                selected.stream().map(AcademicRecord::getAttendanceRate).toList());
        BigDecimal studyHours = StudentPerformanceService.average(
                selected.stream().map(AcademicRecord::getStudyHours).toList());
        BigDecimal assignmentCompletion = StudentPerformanceService.average(
                selected.stream().map(AcademicRecord::getAssignmentCompletion).toList());

        LocalDate cutoff = LocalDate.now().minusDays(30);
        List<LearningActivity> recentActivities = learningActivityRepository
                .findByStudentIdAndActivityDateGreaterThanEqual(studentId, cutoff);
        int lmsActivity = recentActivities.stream()
                .mapToInt(la -> la.getLoginCount() + la.getResourceViews() + la.getQuizAttempts())
                .sum();

        return new AiFeaturesDto(gpa, attendanceRate, studyHours, assignmentCompletion, lmsActivity);
    }
}

