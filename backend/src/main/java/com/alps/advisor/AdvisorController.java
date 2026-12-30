package com.alps.advisor;

import com.alps.advisor.dto.AdvisorAssignmentResponse;
import com.alps.advisor.dto.AdvisorResponse;
import com.alps.advisor.dto.AssignStudentRequest;
import com.alps.advisor.dto.CreateAdvisorRequest;
import com.alps.advisor.dto.UpdateAdvisorRequest;
import com.alps.common.PageResponse;
import com.alps.dashboard.DashboardService;
import com.alps.dashboard.dto.StudentDashboardResponse;
import com.alps.prediction.RiskLevel;
import com.alps.student.dto.StudentResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/advisors")
@Tag(name = "Advisors", description = "Academic advisor management and student assignments")
public class AdvisorController {

    private final AdvisorService advisorService;
    private final DashboardService dashboardService;

    public AdvisorController(AdvisorService advisorService, DashboardService dashboardService) {
        this.advisorService = advisorService;
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<AdvisorResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String department,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.from(advisorService.search(q, department, pageable));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public AdvisorResponse create(@Valid @RequestBody CreateAdvisorRequest request) {
        return advisorService.create(request);
    }

    @GetMapping("/students")
    @PreAuthorize("hasAnyRole('ADVISOR', 'ADMIN')")
    public PageResponse<StudentResponse> getAssignedStudents(
            @RequestParam(required = false) Long advisorId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) RiskLevel riskLevel,
            @RequestParam(required = false) String predictedClass,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.from(advisorService.getAssignedStudents(advisorId, q, riskLevel, predictedClass, pageable));
    }

    @GetMapping("/students/{studentId}")
    @PreAuthorize("hasAnyRole('ADVISOR', 'ADMIN')")
    public StudentDashboardResponse getAssignedStudent(@PathVariable Long studentId) {
        return dashboardService.getStudentDashboard(studentId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public AdvisorResponse getById(@PathVariable Long id) {
        return advisorService.getById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public AdvisorResponse update(@PathVariable Long id, @Valid @RequestBody UpdateAdvisorRequest request) {
        return advisorService.update(id, request);
    }

    @PostMapping("/{advisorId}/assignments")
    @PreAuthorize("hasRole('ADMIN')")
    public AdvisorAssignmentResponse assignStudent(
            @PathVariable Long advisorId,
            @Valid @RequestBody AssignStudentRequest request
    ) {
        return advisorService.assignStudent(advisorId, request);
    }

    @DeleteMapping("/{advisorId}/assignments/{studentId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unassignStudent(@PathVariable Long advisorId, @PathVariable Long studentId) {
        advisorService.unassignStudent(advisorId, studentId);
    }
}

