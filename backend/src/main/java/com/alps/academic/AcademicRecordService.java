package com.alps.academic;

import com.alps.academic.dto.AcademicRecordRequest;
import com.alps.academic.dto.AcademicRecordResponse;
import com.alps.audit.AuditService;
import com.alps.common.exception.DuplicateResourceException;
import com.alps.common.exception.ResourceNotFoundException;
import com.alps.security.AccessControlService;
import com.alps.student.Student;
import com.alps.student.StudentRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AcademicRecordService {

    private static final BigDecimal TEN = BigDecimal.TEN;
    private static final BigDecimal FOUR = new BigDecimal("4.0");

    private final AcademicRecordRepository academicRecordRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final SemesterRepository semesterRepository;
    private final AccessControlService accessControlService;
    private final AuditService auditService;

    public AcademicRecordService(
            AcademicRecordRepository academicRecordRepository,
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            SemesterRepository semesterRepository,
            AccessControlService accessControlService,
            AuditService auditService
    ) {
        this.academicRecordRepository = academicRecordRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.semesterRepository = semesterRepository;
        this.accessControlService = accessControlService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public Page<AcademicRecordResponse> search(Long studentId, Long semesterId, Long courseId, Pageable pageable) {
        Long effectiveStudentId = resolveReadableStudentFilter(studentId);
        return academicRecordRepository.search(effectiveStudentId, semesterId, courseId, pageable)
                .map(AcademicRecordResponse::from);
    }

    @Transactional(readOnly = true)
    public AcademicRecordResponse getById(Long id) {
        AcademicRecord record = findEntityById(id);
        accessControlService.assertCanReadStudent(record.getStudent().getId());
        return AcademicRecordResponse.from(record);
    }

    @Transactional
    public AcademicRecordResponse create(AcademicRecordRequest req) {
        if (academicRecordRepository.existsByStudentIdAndCourseIdAndSemesterId(req.studentId(), req.courseId(), req.semesterId())) {
            throw new DuplicateResourceException("Đã tồn tại bản ghi học tập cho sinh viên, môn học và học kỳ này");
        }
        Student student = studentRepository.findById(req.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + req.studentId()));
        Course course = courseRepository.findById(req.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học với ID: " + req.courseId()));
        Semester semester = semesterRepository.findById(req.semesterId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy học kỳ với ID: " + req.semesterId()));

        AcademicRecord record = new AcademicRecord();
        applyFields(record, student, course, semester, req);
        AcademicRecord saved = academicRecordRepository.save(record);

        AcademicRecordResponse resp = AcademicRecordResponse.from(saved);
        auditService.log("ACADEMIC_RECORD_CREATED", "ACADEMIC_RECORD", String.valueOf(saved.getId()), null, resp);
        return resp;
    }

    @Transactional
    public AcademicRecordResponse update(Long id, AcademicRecordRequest req) {
        AcademicRecord record = findEntityById(id);
        AcademicRecordResponse before = AcademicRecordResponse.from(record);

        boolean keyChanged = !record.getStudent().getId().equals(req.studentId())
                || !record.getCourse().getId().equals(req.courseId())
                || !record.getSemester().getId().equals(req.semesterId());
        if (keyChanged && academicRecordRepository.existsByStudentIdAndCourseIdAndSemesterId(req.studentId(), req.courseId(), req.semesterId())) {
            throw new DuplicateResourceException("Đã tồn tại bản ghi học tập cho sinh viên, môn học và học kỳ này");
        }

        Student student = studentRepository.findById(req.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + req.studentId()));
        Course course = courseRepository.findById(req.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học với ID: " + req.courseId()));
        Semester semester = semesterRepository.findById(req.semesterId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy học kỳ với ID: " + req.semesterId()));

        applyFields(record, student, course, semester, req);
        AcademicRecordResponse after = AcademicRecordResponse.from(academicRecordRepository.save(record));
        auditService.log("ACADEMIC_RECORD_UPDATED", "ACADEMIC_RECORD", String.valueOf(id), before, after);
        return after;
    }

    @Transactional
    public void delete(Long id) {
        AcademicRecord record = findEntityById(id);
        AcademicRecordResponse before = AcademicRecordResponse.from(record);
        academicRecordRepository.delete(record);
        auditService.log("ACADEMIC_RECORD_DELETED", "ACADEMIC_RECORD", String.valueOf(id), before, null);
    }

    public static BigDecimal computeGpa4FromScore(BigDecimal score) {
        return score.multiply(FOUR).divide(TEN, 2, RoundingMode.HALF_UP);
    }

    private void applyFields(AcademicRecord record, Student student, Course course, Semester semester, AcademicRecordRequest req) {
        record.setStudent(student);
        record.setCourse(course);
        record.setSemester(semester);
        record.setScore(req.score().setScale(2, RoundingMode.HALF_UP));
        BigDecimal gpa = req.gpa() != null ? req.gpa().setScale(2, RoundingMode.HALF_UP) : computeGpa4FromScore(req.score());
        record.setGpa(gpa);
        record.setAttendanceRate(req.attendanceRate().setScale(2, RoundingMode.HALF_UP));
        record.setStudyHours(req.studyHours().setScale(2, RoundingMode.HALF_UP));
        record.setAssignmentCompletion(req.assignmentCompletion().setScale(2, RoundingMode.HALF_UP));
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
        // ADVISOR must specify a studentId they are assigned to
        if (requestedStudentId == null) {
            throw new IllegalArgumentException("Cố vấn phải truyền tham số studentId khi tra cứu bản ghi học tập");
        }
        accessControlService.assertCanReadStudent(requestedStudentId);
        return requestedStudentId;
    }

    private AcademicRecord findEntityById(Long id) {
        return academicRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bản ghi học tập với ID: " + id));
    }
}

