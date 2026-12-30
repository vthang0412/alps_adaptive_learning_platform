package com.alps.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.alps.advisor.AdvisorRepository;
import com.alps.advisor.AdvisorStudentRepository;
import com.alps.common.exception.ForbiddenAccessException;
import com.alps.common.exception.ResourceNotFoundException;
import com.alps.student.Student;
import com.alps.student.StudentRepository;
import com.alps.user.Role;
import com.alps.user.RoleName;
import com.alps.user.User;
import com.alps.user.UserStatus;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class AccessControlServiceTest {

    private final StudentRepository studentRepository = mock(StudentRepository.class);
    private final AdvisorRepository advisorRepository = mock(AdvisorRepository.class);
    private final AdvisorStudentRepository advisorStudentRepository = mock(AdvisorStudentRepository.class);
    private final AccessControlService service = new AccessControlService(studentRepository, advisorRepository, advisorStudentRepository);

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(Long userId, RoleName roleName) {
        Role r = new Role();
        r.setName(roleName);
        User u = new User();
        u.setId(userId);
        u.setUsername("u" + userId);
        u.setEmail("u" + userId + "@alps.edu.vn");
        u.setPasswordHash("hash");
        u.setRole(r);
        u.setStatus(UserStatus.ACTIVE);
        CustomUserDetails details = new CustomUserDetails(u);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(details, "token", details.getAuthorities())
        );
    }

    @Test
    void studentWithoutProfileGets404OnRequireCurrentStudentId() {
        authenticateAs(5L, RoleName.STUDENT);
        when(studentRepository.findByUserId(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(service::requireCurrentStudentId)
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void studentCanReadOwnIdButNotAnotherStudent() {
        authenticateAs(6L, RoleName.STUDENT);
        Student s = new Student();
        s.setId(100L);
        when(studentRepository.findByUserId(6L)).thenReturn(Optional.of(s));

        service.assertCanReadStudent(100L);
        assertThatThrownBy(() -> service.assertCanReadStudent(200L))
                .isInstanceOf(ForbiddenAccessException.class);
    }

    @Test
    void adminMustProvideAdvisorIdWhenResolvingAdvisorTarget() {
        authenticateAs(1L, RoleName.ADMIN);
        assertThatThrownBy(() -> service.resolveTargetAdvisorId(null))
                .isInstanceOf(IllegalArgumentException.class);

        when(advisorRepository.existsById(7L)).thenReturn(true);
        assertThat(service.resolveTargetAdvisorId(7L)).isEqualTo(7L);
    }
}

