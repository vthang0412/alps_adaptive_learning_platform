package com.alps.student;

import com.alps.academic.StudentPerformanceService;
import com.alps.academic.dto.StudentPerformanceResponse;
import com.alps.common.PageResponse;
import com.alps.lms.LearningActivityService;
import com.alps.lms.dto.LearningActivityResponse;
import com.alps.prediction.PredictionService;
import com.alps.prediction.RiskLevel;
import com.alps.prediction.dto.PredictionResponse;
import com.alps.student.dto.CreateStudentRequest;
import com.alps.student.dto.StudentResponse;
import com.alps.student.dto.UpdateStudentProfileRequest;
import com.alps.student.dto.UpdateStudentRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/students")
@Tag(name = "Students", description = "Student profiles and academic overview")
public class StudentController {

    private final StudentService studentService;
    private final StudentPerformanceService studentPerformanceService;
    private final LearningActivityService learningActivityService;
    private final PredictionService predictionService;

    public StudentController(
            StudentService studentService,
            StudentPerformanceService studentPerformanceService,
            LearningActivityService learningActivityService,
            PredictionService predictionService
    ) {
        this.studentService = studentService;
        this.studentPerformanceService = studentPerformanceService;
        this.learningActivityService = learningActivityService;
        this.predictionService = predictionService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<StudentResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) Integer enrollmentYear,
            @RequestParam(required = false) Long advisorId,
            @RequestParam(required = false) RiskLevel riskLevel,
            @RequestParam(required = false) String predictedClass,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.from(studentService.search(q, major, enrollmentYear, advisorId, riskLevel, predictedClass, pageable));
    }

    @GetMapping("/{id}")
    public StudentResponse getById(@PathVariable Long id) {
        return studentService.getById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse create(@Valid @RequestBody CreateStudentRequest request) {
        return studentService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody UpdateStudentRequest request) {
        return studentService.update(id, request);
    }

    @PatchMapping("/{id}/profile")
    public StudentResponse updateProfile(@PathVariable Long id, @Valid @RequestBody UpdateStudentProfileRequest request) {
        return studentService.updateProfile(id, request);
    }

    @GetMapping("/{id}/performance")
    public StudentPerformanceResponse getPerformance(@PathVariable Long id) {
        return studentPerformanceService.getStudentPerformance(id);
    }

    @GetMapping("/{id}/activities")
    public PageResponse<LearningActivityResponse> getActivities(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by(Sort.Direction.DESC, "activityDate"));
        return PageResponse.from(learningActivityService.listForStudent(id, fromDate, toDate, pageable));
    }

    @GetMapping("/{id}/predictions")
    public PageResponse<PredictionResponse> getPredictions(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100));
        return PageResponse.from(predictionService.getStudentPredictions(id, pageable));
    }
}
