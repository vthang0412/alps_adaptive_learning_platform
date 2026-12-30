package com.alps.security;

import com.alps.advisor.Advisor;
import com.alps.advisor.AdvisorRepository;
import com.alps.advisor.AdvisorStudentRepository;
import com.alps.common.exception.ForbiddenAccessException;
import com.alps.common.exception.ResourceNotFoundException;
import com.alps.student.Student;
import com.alps.student.StudentRepository;
import com.alps.user.RoleName;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccessControlService {

    private final StudentRepository studentRepository;
    private final AdvisorRepository advisorRepository;
    private final AdvisorStudentRepository advisorStudentRepository;

    public AccessControlService(
            StudentRepository studentRepository,
            AdvisorRepository advisorRepository,
            AdvisorStudentRepository advisorStudentRepository
    ) {
        this.studentRepository = studentRepository;
        this.advisorRepository = advisorRepository;
        this.advisorStudentRepository = advisorStudentRepository;
    }

    public CustomUserDetails getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            throw new BadCredentialsException("Yêu cầu xác thực hợp lệ");
        }
        return details;
    }

    public boolean isAdmin() {
        return getCurrentUser().getRoleName() == RoleName.ADMIN;
    }

    public boolean isStudent() {
        return getCurrentUser().getRoleName() == RoleName.STUDENT;
    }

    public boolean isAdvisor() {
        return getCurrentUser().getRoleName() == RoleName.ADVISOR;
    }

    @Transactional(readOnly = true)
    public Long requireCurrentStudentId() {
        CustomUserDetails user = getCurrentUser();
        return studentRepository.findByUserId(user.getUserId())
                .map(Student::getId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản sinh viên chưa có hồ sơ sinh viên"));
    }

    @Transactional(readOnly = true)
    public Long requireCurrentAdvisorId() {
        CustomUserDetails user = getCurrentUser();
        return advisorRepository.findByUserId(user.getUserId())
                .map(Advisor::getId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản cố vấn chưa có hồ sơ cố vấn"));
    }

    @Transactional(readOnly = true)
    public void assertCanReadStudent(Long studentId) {
        CustomUserDetails user = getCurrentUser();
        if (user.getRoleName() == RoleName.ADMIN) {
            return;
        }
        if (user.getRoleName() == RoleName.STUDENT) {
            Long ownStudentId = requireCurrentStudentId();
            if (!ownStudentId.equals(studentId)) {
                throw new ForbiddenAccessException("Sinh viên chỉ được phép truy cập dữ liệu của bản thân");
            }
            return;
        }
        if (user.getRoleName() == RoleName.ADVISOR) {
            if (!advisorStudentRepository.existsByAdvisorUserIdAndStudentIdAndActiveTrue(user.getUserId(), studentId)) {
                throw new ForbiddenAccessException("Cố vấn chỉ được phép truy cập sinh viên được phân công");
            }
            return;
        }
        throw new ForbiddenAccessException("Bạn không có quyền truy cập dữ liệu sinh viên này");
    }

    @Transactional(readOnly = true)
    public void assertCanUpdateStudentProfile(Long studentId) {
        CustomUserDetails user = getCurrentUser();
        if (user.getRoleName() == RoleName.ADMIN) {
            return;
        }
        if (user.getRoleName() == RoleName.STUDENT) {
            Long ownStudentId = requireCurrentStudentId();
            if (ownStudentId.equals(studentId)) {
                return;
            }
        }
        throw new ForbiddenAccessException("Bạn không có quyền cập nhật hồ sơ sinh viên này");
    }

    @Transactional(readOnly = true)
    public void assertCanManageStudentLearningPath(Long studentId) {
        CustomUserDetails user = getCurrentUser();
        if (user.getRoleName() == RoleName.ADMIN) {
            return;
        }
        if (user.getRoleName() == RoleName.ADVISOR) {
            if (advisorStudentRepository.existsByAdvisorUserIdAndStudentIdAndActiveTrue(user.getUserId(), studentId)) {
                return;
            }
        }
        throw new ForbiddenAccessException("Chỉ quản trị viên hoặc cố vấn phụ trách mới có quyền quản lý lộ trình học tập");
    }

    @Transactional(readOnly = true)
    public void assertCanUpdateStudentGoal(Long studentId) {
        CustomUserDetails user = getCurrentUser();
        if (user.getRoleName() == RoleName.ADMIN) {
            return;
        }
        if (user.getRoleName() == RoleName.STUDENT) {
            Long ownStudentId = requireCurrentStudentId();
            if (ownStudentId.equals(studentId)) {
                return;
            }
        }
        throw new ForbiddenAccessException("Chỉ sinh viên sở hữu mục tiêu hoặc quản trị viên mới được cập nhật trạng thái mục tiêu");
    }

    @Transactional(readOnly = true)
    public Long resolveTargetAdvisorId(Long requestedAdvisorId) {
        CustomUserDetails user = getCurrentUser();
        if (user.getRoleName() == RoleName.ADMIN) {
            if (requestedAdvisorId == null) {
                throw new IllegalArgumentException("Quản trị viên phải truyền tham số advisorId");
            }
            if (!advisorRepository.existsById(requestedAdvisorId)) {
                throw new ResourceNotFoundException("Không tìm thấy cố vấn với ID: " + requestedAdvisorId);
            }
            return requestedAdvisorId;
        }
        if (user.getRoleName() == RoleName.ADVISOR) {
            Long ownAdvisorId = requireCurrentAdvisorId();
            if (requestedAdvisorId != null && !ownAdvisorId.equals(requestedAdvisorId)) {
                throw new ForbiddenAccessException("Cố vấn chỉ được phép truy cập dữ liệu của chính mình");
            }
            return ownAdvisorId;
        }
        throw new ForbiddenAccessException("Bạn không có quyền truy cập chức năng cố vấn học tập");
    }
}

