package com.alps.academic;

import com.alps.academic.dto.SemesterRequest;
import com.alps.academic.dto.SemesterResponse;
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
@RequestMapping("/api/v1/semesters")
@Tag(name = "Semesters", description = "Academic semester management")
public class SemesterController {

    private final SemesterRepository semesterRepository;

    public SemesterController(SemesterRepository semesterRepository) {
        this.semesterRepository = semesterRepository;
    }

    @GetMapping
    public PageResponse<SemesterResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by(Sort.Direction.DESC, "startDate"));
        return PageResponse.from(semesterRepository.findAll(pageable).map(SemesterResponse::from));
    }

    @GetMapping("/{id}")
    public SemesterResponse getById(@PathVariable Long id) {
        Semester s = semesterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy học kỳ với ID: " + id));
        return SemesterResponse.from(s);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public SemesterResponse create(@Valid @RequestBody SemesterRequest req) {
        if (req.endDate().isBefore(req.startDate())) {
            throw new IllegalArgumentException("Ngày kết thúc học kỳ không được trước ngày bắt đầu");
        }
        String code = req.code().trim();
        if (semesterRepository.existsByCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Mã học kỳ đã tồn tại: " + code);
        }
        if (req.isCurrent()) {
            clearCurrentFlag();
        }
        Semester s = new Semester();
        s.setCode(code);
        s.setName(req.name().trim());
        s.setStartDate(req.startDate());
        s.setEndDate(req.endDate());
        s.setCurrent(req.isCurrent());
        return SemesterResponse.from(semesterRepository.save(s));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public SemesterResponse update(@PathVariable Long id, @Valid @RequestBody SemesterRequest req) {
        if (req.endDate().isBefore(req.startDate())) {
            throw new IllegalArgumentException("Ngày kết thúc học kỳ không được trước ngày bắt đầu");
        }
        Semester s = semesterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy học kỳ với ID: " + id));
        String code = req.code().trim();
        if (!s.getCode().equalsIgnoreCase(code) && semesterRepository.existsByCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Mã học kỳ đã tồn tại: " + code);
        }
        if (req.isCurrent() && !s.isCurrent()) {
            clearCurrentFlag();
        }
        s.setCode(code);
        s.setName(req.name().trim());
        s.setStartDate(req.startDate());
        s.setEndDate(req.endDate());
        s.setCurrent(req.isCurrent());
        return SemesterResponse.from(semesterRepository.save(s));
    }

    private void clearCurrentFlag() {
        semesterRepository.findFirstByCurrentTrue().ifPresent(existing -> {
            existing.setCurrent(false);
            semesterRepository.save(existing);
        });
    }
}

