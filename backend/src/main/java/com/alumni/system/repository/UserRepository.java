package com.alumni.system.repository;

import com.alumni.system.entity.User;
import com.alumni.system.enums.RoleName;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmail(String email);

    Optional<User> findByVerificationToken(String verificationToken);

    Optional<User> findByResetToken(String resetToken);

    @Query("SELECT u FROM User u WHERE u.role.roleName = :roleName")
    Page<User> findAllByRoleName(@Param("roleName") RoleName roleName, Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.role.roleName = :roleName " +
           "AND (LOWER(u.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<User> searchByRoleAndKeyword(
            @Param("roleName") RoleName roleName,
            @Param("keyword") String keyword,
            Pageable pageable);

    long countByRole_RoleName(RoleName roleName);
}
