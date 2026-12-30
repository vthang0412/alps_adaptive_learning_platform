package com.alps.academic;

import com.alps.academic.dto.CourseRequest;
import com.alps.academic.dto.CourseResponse;
import com.alps.common.PageResponse;
import com.alps.common.exception.DuplicateResourceException;
import com.alps.common.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/courses")
@Tag(name = "Courses", description = "Course catalog management")
public class CourseController {

    private final CourseRepository courseRepository;

    public CourseController(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @GetMapping
    public PageResponse<CourseResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String department,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by("courseCode"));
        return PageResponse.from(courseRepository.search(q, department, pageable).map(CourseResponse::from));
    }

    @GetMapping("/{id}")
    public CourseResponse getById(@PathVariable Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học với ID: " + id));
        return CourseResponse.from(course);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public CourseResponse create(@Valid @RequestBody CourseRequest req) {
        String code = req.courseCode().trim();
        if (courseRepository.existsByCourseCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Mã môn học đã tồn tại: " + code);
        }
        Course c = new Course();
        c.setCourseCode(code);
        c.setCourseName(req.courseName().trim());
        c.setCredits(req.credits());
        c.setDepartment(req.department() != null ? req.department().trim() : null);
        c.setDescription(req.description());
        return CourseResponse.from(courseRepository.save(c));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseRequest req) {
        Course c = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học với ID: " + id));
        String code = req.courseCode().trim();
        if (!c.getCourseCode().equalsIgnoreCase(code) && courseRepository.existsByCourseCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Mã môn học đã tồn tại: " + code);
        }
        c.setCourseCode(code);
        c.setCourseName(req.courseName().trim());
        c.setCredits(req.credits());
        c.setDepartment(req.department() != null ? req.department().trim() : null);
        c.setDescription(req.description());
        return CourseResponse.from(courseRepository.save(c));
    }
}

