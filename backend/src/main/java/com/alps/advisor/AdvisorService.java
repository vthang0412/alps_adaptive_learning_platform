package com.alps.advisor;

import com.alps.advisor.dto.AdvisorAssignmentResponse;
import com.alps.advisor.dto.AdvisorResponse;
import com.alps.advisor.dto.AssignStudentRequest;
import com.alps.advisor.dto.CreateAdvisorRequest;
import com.alps.advisor.dto.UpdateAdvisorRequest;
import com.alps.audit.AuditService;
import com.alps.common.exception.DuplicateResourceException;
import com.alps.common.exception.ResourceNotFoundException;
import com.alps.prediction.RiskLevel;
import com.alps.security.AccessControlService;
import com.alps.student.Student;
import com.alps.student.StudentRepository;
import com.alps.student.dto.StudentResponse;
import com.alps.user.RoleName;
import com.alps.user.User;
import com.alps.user.UserService;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdvisorService {

    private final AdvisorRepository advisorRepository;
    private final AdvisorStudentRepository advisorStudentRepository;
    private final StudentRepository studentRepository;
    private final UserService userService;
    private final AccessControlService accessControlService;
    private final AuditService auditService;

    public AdvisorService(
            AdvisorRepository advisorRepository,
            AdvisorStudentRepository advisorStudentRepository,
            StudentRepository studentRepository,
            UserService userService,
            AccessControlService accessControlService,
            AuditService auditService
    ) {
        this.advisorRepository = advisorRepository;
        this.advisorStudentRepository = advisorStudentRepository;
        this.studentRepository = studentRepository;
        this.userService = userService;
        this.accessControlService = accessControlService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public Page<AdvisorResponse> search(String q, String department, Pageable pageable) {
        return advisorRepository.search(q, department, pageable)
                .map(a -> AdvisorResponse.from(a, advisorStudentRepository.countByAdvisorIdAndActiveTrue(a.getId())));
    }

    @Transactional(readOnly = true)
    public AdvisorResponse getById(Long id) {
        Advisor advisor = findEntityById(id);
        return AdvisorResponse.from(advisor, advisorStudentRepository.countByAdvisorIdAndActiveTrue(advisor.getId()));
    }

    @Transactional
    public AdvisorResponse create(CreateAdvisorRequest req) {
        String code = req.advisorCode().trim();
        if (advisorRepository.existsByAdvisorCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Mã cố vấn đã tồn tại: " + code);
        }

        User user = resolveOrCreateAdvisorUser(req);

        Advisor advisor = new Advisor();
        advisor.setUser(user);
        advisor.setAdvisorCode(code);
        advisor.setFullName(req.fullName().trim());
        advisor.setDepartment(req.department() != null ? req.department().trim() : null);
        advisor.setPhone(req.phone() != null ? req.phone().trim() : null);
        Advisor saved = advisorRepository.save(advisor);

        AdvisorResponse resp = AdvisorResponse.from(saved, 0L);
        auditService.log("ADVISOR_CREATED", "ADVISOR", String.valueOf(saved.getId()), null, resp);
        return resp;
    }

    @Transactional
    public AdvisorResponse update(Long id, UpdateAdvisorRequest req) {
        Advisor advisor = findEntityById(id);
        AdvisorResponse before = AdvisorResponse.from(advisor, advisorStudentRepository.countByAdvisorIdAndActiveTrue(id));
        advisor.setFullName(req.fullName().trim());
        advisor.setDepartment(req.department() != null ? req.department().trim() : null);
        advisor.setPhone(req.phone() != null ? req.phone().trim() : null);
        Advisor saved = advisorRepository.save(advisor);
        AdvisorResponse after = AdvisorResponse.from(saved, advisorStudentRepository.countByAdvisorIdAndActiveTrue(id));
        auditService.log("ADVISOR_UPDATED", "ADVISOR", String.valueOf(id), before, after);
        return after;
    }

    @Transactional
    public AdvisorAssignmentResponse assignStudent(Long advisorId, AssignStudentRequest req) {
        Advisor advisor = findEntityById(advisorId);
        Student student = studentRepository.findByIdForUpdate(req.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + req.studentId()));

        Instant now = Instant.now();
        List<AdvisorStudent> currentActive = advisorStudentRepository.findByStudentIdAndActiveTrue(student.getId());
        for (AdvisorStudent existing : currentActive) {
            existing.setActive(false);
            existing.setUnassignedAt(now);
            advisorStudentRepository.save(existing);
        }

        AdvisorStudent assignment = new AdvisorStudent();
        assignment.setAdvisor(advisor);
        assignment.setStudent(student);
        assignment.setAssignedAt(now);
        assignment.setActive(true);
        assignment.setNotes(req.notes());
        AdvisorStudent saved = advisorStudentRepository.save(assignment);

        student.setCurrentAdvisor(advisor);
        studentRepository.save(student);

        AdvisorAssignmentResponse resp = AdvisorAssignmentResponse.from(saved);
        auditService.log("ADVISOR_ASSIGNED", "ADVISOR_STUDENT", String.valueOf(saved.getId()), null, resp);
        return resp;
    }

    @Transactional
    public void unassignStudent(Long advisorId, Long studentId) {
        Student student = studentRepository.findByIdForUpdate(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + studentId));
        AdvisorStudent active = advisorStudentRepository.findByAdvisorIdAndStudentIdAndActiveTrue(advisorId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phân công đang hoạt động giữa cố vấn và sinh viên"));
        active.setActive(false);
        active.setUnassignedAt(Instant.now());
        advisorStudentRepository.save(active);

        if (student.getCurrentAdvisor() != null && student.getCurrentAdvisor().getId().equals(advisorId)) {
            student.setCurrentAdvisor(null);
            studentRepository.save(student);
        }
        auditService.log("ADVISOR_UNASSIGNED", "ADVISOR_STUDENT", String.valueOf(active.getId()),
                AdvisorAssignmentResponse.from(active), null);
    }

    @Transactional(readOnly = true)
    public Page<StudentResponse> getAssignedStudents(
            Long requestedAdvisorId,
            String q,
            RiskLevel riskLevel,
            String predictedClass,
            Pageable pageable
    ) {
        Long advisorId = accessControlService.resolveTargetAdvisorId(requestedAdvisorId);
        return studentRepository.search(q, null, null, advisorId, riskLevel, predictedClass, pageable)
                .map(StudentResponse::from);
    }

    @Transactional(readOnly = true)
    public StudentResponse getAssignedStudentDetail(Long studentId) {
        accessControlService.assertCanReadStudent(studentId);
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + studentId));
        return StudentResponse.from(student);
    }

    public Advisor findEntityById(Long id) {
        return advisorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cố vấn với ID: " + id));
    }

    private User resolveOrCreateAdvisorUser(CreateAdvisorRequest req) {
        if (req.userId() != null) {
            User existing = userService.findEntityById(req.userId());
            if (existing.getRole().getName() != RoleName.ADVISOR) {
                throw new IllegalArgumentException("Tài khoản được liên kết phải có vai trò ADVISOR");
            }
            if (advisorRepository.existsByUserId(existing.getId())) {
                throw new DuplicateResourceException("Tài khoản này đã được gắn hồ sơ cố vấn");
            }
            return existing;
        }
        if (req.username() == null || req.username().isBlank()
                || req.email() == null || req.email().isBlank()
                || req.password() == null || req.password().isBlank()) {
            throw new IllegalArgumentException("Cần cung cấp userId hoặc đầy đủ username, email, password để tạo cố vấn");
        }
        return userService.createUserEntity(req.username(), req.email(), req.password(), RoleName.ADVISOR);
    }
}

