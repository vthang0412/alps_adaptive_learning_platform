package com.alps.user;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsernameIgnoreCase(String username);
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByUsernameIgnoreCase(String username);
    boolean existsByEmailIgnoreCase(String email);
    long countByRoleName(RoleName roleName);
    long countByStatus(UserStatus status);

    @Query("""
            SELECT u FROM User u
            WHERE (:roleName IS NULL OR u.role.name = :roleName)
              AND (:status IS NULL OR u.status = :status)
              AND (:q IS NULL OR :q = '' OR LOWER(u.username) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%')))
            """)
    Page<User> search(
            @Param("roleName") RoleName roleName,
            @Param("status") UserStatus status,
            @Param("q") String q,
            Pageable pageable
    );
}
