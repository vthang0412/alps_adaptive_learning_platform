package com.alps.academic;

import com.alps.academic.dto.AcademicRecordRequest;
import com.alps.academic.dto.AcademicRecordResponse;
import com.alps.common.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/academic-records")
@Tag(name = "Academic Records", description = "Academic scores, GPA, attendance, and study metrics")
public class AcademicRecordController {

    private final AcademicRecordService academicRecordService;

    public AcademicRecordController(AcademicRecordService academicRecordService) {
        this.academicRecordService = academicRecordService;
    }

    @GetMapping
    public PageResponse<AcademicRecordResponse> list(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long semesterId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by(Sort.Direction.DESC, "recordedAt"));
        return PageResponse.from(academicRecordService.search(studentId, semesterId, courseId, pageable));
    }

    @GetMapping("/{id}")
    public AcademicRecordResponse getById(@PathVariable Long id) {
        return academicRecordService.getById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public AcademicRecordResponse create(@Valid @RequestBody AcademicRecordRequest request) {
        return academicRecordService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public AcademicRecordResponse update(@PathVariable Long id, @Valid @RequestBody AcademicRecordRequest request) {
        return academicRecordService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        academicRecordService.delete(id);
    }
}

