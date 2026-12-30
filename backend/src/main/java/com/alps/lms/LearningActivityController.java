package com.alps.lms;

import com.alps.common.PageResponse;
import com.alps.lms.dto.LearningActivityRequest;
import com.alps.lms.dto.LearningActivityResponse;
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
@RequestMapping("/api/v1/learning-activities")
@Tag(name = "LMS Activities", description = "Student LMS engagement and activity tracking")
public class LearningActivityController {

    private final LearningActivityService learningActivityService;

    public LearningActivityController(LearningActivityService learningActivityService) {
        this.learningActivityService = learningActivityService;
    }

    @GetMapping
    public PageResponse<LearningActivityResponse> list(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by(Sort.Direction.DESC, "activityDate"));
        return PageResponse.from(learningActivityService.search(studentId, fromDate, toDate, pageable));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public LearningActivityResponse create(@Valid @RequestBody LearningActivityRequest request) {
        return learningActivityService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public LearningActivityResponse update(@PathVariable Long id, @Valid @RequestBody LearningActivityRequest request) {
        return learningActivityService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        learningActivityService.delete(id);
    }
}

