package com.alps.dashboard.dto;

import com.alps.academic.dto.SemesterPerformanceDto;
import com.alps.academic.dto.WeakCourseDto;
import com.alps.learningpath.dto.LearningPathResponse;
import com.alps.lms.dto.LearningActivityResponse;
import com.alps.prediction.dto.PredictionResponse;
import com.alps.student.dto.StudentResponse;
import java.math.BigDecimal;
import java.util.List;

public record StudentDashboardResponse(
        StudentResponse profile,
        BigDecimal currentGpa,
        BigDecimal averageAttendanceRate,
        BigDecimal averageStudyHours,
        BigDecimal averageAssignmentCompletion,
        List<SemesterPerformanceDto> semesterTrends,
        PredictionResponse latestPrediction,
        PredictionResponse latestClassification,
        PredictionResponse latestClustering,
        List<WeakCourseDto> weakCourses,
        List<LearningPathResponse> activeLearningPaths,
        double overallGoalProgressPercent,
        List<LearningActivityResponse> recentActivities,
        List<PredictionResponse> predictionHistory
) {
}

