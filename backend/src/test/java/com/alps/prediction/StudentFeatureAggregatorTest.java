package com.alps.prediction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.alps.academic.AcademicRecord;
import com.alps.academic.AcademicRecordRepository;
import com.alps.academic.Course;
import com.alps.academic.Semester;
import com.alps.ai.dto.AiFeaturesDto;
import com.alps.common.exception.BusinessValidationException;
import com.alps.lms.LearningActivity;
import com.alps.lms.LearningActivityRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class StudentFeatureAggregatorTest {

    private final AcademicRecordRepository academicRecordRepository = mock(AcademicRecordRepository.class);
    private final LearningActivityRepository learningActivityRepository = mock(LearningActivityRepository.class);
    private final StudentFeatureAggregator aggregator = new StudentFeatureAggregator(academicRecordRepository, learningActivityRepository);

    @Test
    void throws422WhenStudentHasNoAcademicRecords() {
        when(academicRecordRepository.findAllByStudentIdWithDetails(1L)).thenReturn(List.of());
        assertThatThrownBy(() -> aggregator.aggregate(1L))
                .isInstanceOf(BusinessValidationException.class);
    }

    @Test
    void prefersCurrentSemesterAndDefaultsLmsActivityToZeroWhenEmpty() {
        Semester oldSem = semester(1L, LocalDate.of(2025, 9, 1), false);
        Semester curSem = semester(2L, LocalDate.of(2026, 9, 1), true);

        AcademicRecord oldRec = record(oldSem, 3, "2.00", "50.00", "2.00", "40.00");
        AcademicRecord curRec = record(curSem, 4, "3.50", "90.00", "12.00", "95.00");

        when(academicRecordRepository.findAllByStudentIdWithDetails(10L)).thenReturn(List.of(oldRec, curRec));
        when(learningActivityRepository.findByStudentIdAndActivityDateGreaterThanEqual(eq(10L), any())).thenReturn(List.of());

        AiFeaturesDto features = aggregator.aggregate(10L);
        assertThat(features.gpa()).isEqualByComparingTo("3.50");
        assertThat(features.attendanceRate()).isEqualByComparingTo("90.00");
        assertThat(features.studyHours()).isEqualByComparingTo("12.00");
        assertThat(features.assignmentCompletion()).isEqualByComparingTo("95.00");
        assertThat(features.lmsActivity()).isEqualTo(0);
    }

    @Test
    void fallsBackToLatestSemesterAndSums30DayLmsActivities() {
        Semester s1 = semester(1L, LocalDate.of(2025, 9, 1), false);
        Semester s2 = semester(2L, LocalDate.of(2026, 2, 1), false);

        AcademicRecord r1 = record(s1, 3, "2.00", "60.00", "4.00", "50.00");
        AcademicRecord r2 = record(s2, 3, "3.00", "80.00", "8.00", "80.00");

        LearningActivity act = new LearningActivity();
        act.setLoginCount(4);
        act.setResourceViews(10);
        act.setQuizAttempts(2);
        act.setActiveMinutes(60);

        when(academicRecordRepository.findAllByStudentIdWithDetails(11L)).thenReturn(List.of(r1, r2));
        when(learningActivityRepository.findByStudentIdAndActivityDateGreaterThanEqual(eq(11L), any())).thenReturn(List.of(act));

        AiFeaturesDto features = aggregator.aggregate(11L);
        assertThat(features.gpa()).isEqualByComparingTo("3.00");
        assertThat(features.lmsActivity()).isEqualTo(16);
    }

    private Semester semester(Long id, LocalDate start, boolean current) {
        Semester s = new Semester();
        s.setId(id);
        s.setStartDate(start);
        s.setCurrent(current);
        return s;
    }

    private AcademicRecord record(Semester sem, int credits, String gpa, String att, String hours, String assign) {
        Course c = new Course();
        c.setCredits(credits);
        AcademicRecord ar = new AcademicRecord();
        ar.setSemester(sem);
        ar.setCourse(c);
        ar.setGpa(new BigDecimal(gpa));
        ar.setAttendanceRate(new BigDecimal(att));
        ar.setStudyHours(new BigDecimal(hours));
        ar.setAssignmentCompletion(new BigDecimal(assign));
        return ar;
    }
}

