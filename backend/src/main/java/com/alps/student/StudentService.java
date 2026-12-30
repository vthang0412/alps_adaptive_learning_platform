package com.alps.student;

import com.alps.advisor.AdvisorService;
import com.alps.advisor.dto.AssignStudentRequest;
import com.alps.audit.AuditService;
import com.alps.common.exception.DuplicateResourceException;
import com.alps.common.exception.ResourceNotFoundException;
import com.alps.prediction.RiskLevel;
import com.alps.security.AccessControlService;
import com.alps.student.dto.CreateStudentRequest;
import com.alps.student.dto.StudentResponse;
import com.alps.student.dto.UpdateStudentProfileRequest;
import com.alps.student.dto.UpdateStudentRequest;
import com.alps.user.RoleName;
import com.alps.user.User;
import com.alps.user.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserService userService;
    private final AdvisorService advisorService;
    private final AccessControlService accessControlService;
    private final AuditService auditService;

    public StudentService(
            StudentRepository studentRepository,
            UserService userService,
            AdvisorService advisorService,
            AccessControlService accessControlService,
            AuditService auditService
    ) {
        this.studentRepository = studentRepository;
        this.userService = userService;
        this.advisorService = advisorService;
        this.accessControlService = accessControlService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public Page<StudentResponse> search(
            String q,
            String major,
            Integer enrollmentYear,
            Long advisorId,
            RiskLevel riskLevel,
            String predictedClass,
            Pageable pageable
    ) {
        return studentRepository.search(q, major, enrollmentYear, advisorId, riskLevel, predictedClass, pageable)
                .map(StudentResponse::from);
    }

    @Transactional(readOnly = true)
    public StudentResponse getById(Long id) {
        accessControlService.assertCanReadStudent(id);
        return StudentResponse.from(findEntityById(id));
    }

    @Transactional
    public StudentResponse create(CreateStudentRequest req) {
        String code = req.studentCode().trim();
        if (studentRepository.existsByStudentCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Mã sinh viên đã tồn tại: " + code);
        }

        User user = resolveOrCreateStudentUser(req);

        Student student = new Student();
        student.setUser(user);
        student.setStudentCode(code);
        student.setFullName(req.fullName().trim());
        student.setMajor(req.major().trim());
        student.setEnrollmentYear(req.enrollmentYear());
        student.setPhone(req.phone() != null ? req.phone().trim() : null);
        Student saved = studentRepository.save(student);

        if (req.advisorId() != null) {
            advisorService.assignStudent(req.advisorId(), new AssignStudentRequest(saved.getId(), "Phân công khi tạo hồ sơ"));
            saved = findEntityById(saved.getId());
        }

        StudentResponse resp = StudentResponse.from(saved);
        auditService.log("STUDENT_CREATED", "STUDENT", String.valueOf(saved.getId()), null, resp);
        return resp;
    }

    @Transactional
    public StudentResponse update(Long id, UpdateStudentRequest req) {
        Student student = findEntityById(id);
        StudentResponse before = StudentResponse.from(student);
        student.setFullName(req.fullName().trim());
        student.setMajor(req.major().trim());
        student.setEnrollmentYear(req.enrollmentYear());
        student.setPhone(req.phone() != null ? req.phone().trim() : null);
        StudentResponse after = StudentResponse.from(studentRepository.save(student));
        auditService.log("STUDENT_UPDATED", "STUDENT", String.valueOf(id), before, after);
        return after;
    }

    @Transactional
    public StudentResponse updateProfile(Long id, UpdateStudentProfileRequest req) {
        accessControlService.assertCanUpdateStudentProfile(id);
        Student student = findEntityById(id);
        StudentResponse before = StudentResponse.from(student);
        student.setFullName(req.fullName().trim());
        student.setPhone(req.phone() != null ? req.phone().trim() : null);
        StudentResponse after = StudentResponse.from(studentRepository.save(student));
        auditService.log("STUDENT_PROFILE_UPDATED", "STUDENT", String.valueOf(id), before, after);
        return after;
    }

    public Student findEntityById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + id));
    }

    private User resolveOrCreateStudentUser(CreateStudentRequest req) {
        if (req.userId() != null) {
            User existing = userService.findEntityById(req.userId());
            if (existing.getRole().getName() != RoleName.STUDENT) {
                throw new IllegalArgumentException("Tài khoản được liên kết phải có vai trò STUDENT");
            }
            if (studentRepository.existsByUserId(existing.getId())) {
                throw new DuplicateResourceException("Tài khoản này đã được gắn hồ sơ sinh viên");
            }
            return existing;
        }
        if (req.username() == null || req.username().isBlank()
                || req.email() == null || req.email().isBlank()
                || req.password() == null || req.password().isBlank()) {
            throw new IllegalArgumentException("Cần cung cấp userId hoặc đầy đủ username, email, password để tạo sinh viên");
        }
        return userService.createUserEntity(req.username(), req.email(), req.password(), RoleName.STUDENT);
    }
}

