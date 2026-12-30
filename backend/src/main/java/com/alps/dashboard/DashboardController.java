package com.alps.dashboard;

import com.alps.dashboard.dto.AdminDashboardResponse;
import com.alps.dashboard.dto.AdvisorDashboardResponse;
import com.alps.dashboard.dto.StudentDashboardResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Dashboards", description = "Student, Advisor, and Admin dashboard analytics")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/students/me/dashboard")
    @PreAuthorize("hasRole('STUDENT')")
    public StudentDashboardResponse studentMeDashboard() {
        return dashboardService.getMyStudentDashboard();
    }

    @GetMapping("/students/{studentId}/dashboard")
    public StudentDashboardResponse studentDashboard(@PathVariable Long studentId) {
        return dashboardService.getStudentDashboard(studentId);
    }

    @GetMapping("/advisors/dashboard")
    @PreAuthorize("hasAnyRole('ADVISOR', 'ADMIN')")
    public AdvisorDashboardResponse advisorDashboard(@RequestParam(required = false) Long advisorId) {
        return dashboardService.getAdvisorDashboard(advisorId);
    }

    @GetMapping("/admin/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public AdminDashboardResponse adminDashboard() {
        return dashboardService.getAdminDashboard();
    }
}

