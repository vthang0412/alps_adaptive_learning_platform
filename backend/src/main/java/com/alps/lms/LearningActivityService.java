package com.alps.lms;

import com.alps.audit.AuditService;
import com.alps.common.exception.DuplicateResourceException;
import com.alps.common.exception.ResourceNotFoundException;
import com.alps.lms.dto.LearningActivityRequest;
import com.alps.lms.dto.LearningActivityResponse;
import com.alps.security.AccessControlService;
import com.alps.student.Student;
import com.alps.student.StudentRepository;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LearningActivityService {

    private final LearningActivityRepository learningActivityRepository;
    private final StudentRepository studentRepository;
    private final AccessControlService accessControlService;
    private final AuditService auditService;

    public LearningActivityService(
            LearningActivityRepository learningActivityRepository,
            StudentRepository studentRepository,
            AccessControlService accessControlService,
            AuditService auditService
    ) {
        this.learningActivityRepository = learningActivityRepository;
        this.studentRepository = studentRepository;
        this.accessControlService = accessControlService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public Page<LearningActivityResponse> search(Long studentId, LocalDate fromDate, LocalDate toDate, Pageable pageable) {
        Long effectiveStudentId = resolveReadableStudentFilter(studentId);
        return learningActivityRepository.search(effectiveStudentId, fromDate, toDate, pageable)
                .map(LearningActivityResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<LearningActivityResponse> listForStudent(Long studentId, LocalDate fromDate, LocalDate toDate, Pageable pageable) {
        accessControlService.assertCanReadStudent(studentId);
        return learningActivityRepository.search(studentId, fromDate, toDate, pageable)
                .map(LearningActivityResponse::from);
    }

    @Transactional
    public LearningActivityResponse create(LearningActivityRequest req) {
        if (learningActivityRepository.existsByStudentIdAndActivityDate(req.studentId(), req.activityDate())) {
            throw new DuplicateResourceException("Đã tồn tại bản ghi hoạt động LMS cho sinh viên trong ngày này");
        }
        Student student = studentRepository.findById(req.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + req.studentId()));

        LearningActivity la = new LearningActivity();
        la.setStudent(student);
        la.setLoginCount(req.loginCount());
        la.setResourceViews(req.resourceViews());
        la.setQuizAttempts(req.quizAttempts());
        la.setActiveMinutes(req.activeMinutes());
        la.setActivityDate(req.activityDate());
        LearningActivity saved = learningActivityRepository.save(la);
        LearningActivityResponse resp = LearningActivityResponse.from(saved);
        auditService.log("LMS_ACTIVITY_CREATED", "LEARNING_ACTIVITY", String.valueOf(saved.getId()), null, resp);
        return resp;
    }

    @Transactional
    public LearningActivityResponse update(Long id, LearningActivityRequest req) {
        LearningActivity la = learningActivityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bản ghi hoạt động LMS với ID: " + id));
        LearningActivityResponse before = LearningActivityResponse.from(la);
        boolean keyChanged = !la.getStudent().getId().equals(req.studentId()) || !la.getActivityDate().equals(req.activityDate());
        if (keyChanged && learningActivityRepository.existsByStudentIdAndActivityDate(req.studentId(), req.activityDate())) {
            throw new DuplicateResourceException("Đã tồn tại bản ghi hoạt động LMS cho sinh viên trong ngày này");
        }
        Student student = studentRepository.findById(req.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + req.studentId()));
        la.setStudent(student);
        la.setLoginCount(req.loginCount());
        la.setResourceViews(req.resourceViews());
        la.setQuizAttempts(req.quizAttempts());
        la.setActiveMinutes(req.activeMinutes());
        la.setActivityDate(req.activityDate());
        LearningActivityResponse after = LearningActivityResponse.from(learningActivityRepository.save(la));
        auditService.log("LMS_ACTIVITY_UPDATED", "LEARNING_ACTIVITY", String.valueOf(id), before, after);
        return after;
    }

    @Transactional
    public void delete(Long id) {
        LearningActivity la = learningActivityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bản ghi hoạt động LMS với ID: " + id));
        LearningActivityResponse before = LearningActivityResponse.from(la);
        learningActivityRepository.delete(la);
        auditService.log("LMS_ACTIVITY_DELETED", "LEARNING_ACTIVITY", String.valueOf(id), before, null);
    }

    private Long resolveReadableStudentFilter(Long requestedStudentId) {
        if (accessControlService.isAdmin()) {
            return requestedStudentId;
        }
        if (accessControlService.isStudent()) {
            Long ownId = accessControlService.requireCurrentStudentId();
            if (requestedStudentId != null && !ownId.equals(requestedStudentId)) {
                accessControlService.assertCanReadStudent(requestedStudentId);
            }
            return ownId;
        }
        if (requestedStudentId == null) {
            throw new IllegalArgumentException("Cố vấn phải truyền tham số studentId khi tra cứu hoạt động LMS");
        }
        accessControlService.assertCanReadStudent(requestedStudentId);
        return requestedStudentId;
    }
}

