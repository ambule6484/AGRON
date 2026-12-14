
package com.agron.repository;

import com.agron.entity.User;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // ==========================================
    // BASIC USER SEARCH
    // ==========================================

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<User> findByMobileNumber(String mobileNumber);

    boolean existsByMobileNumber(String mobileNumber);


    // ==========================================
    // FIND USERS BY ROLE
    // ==========================================

    List<User> findByRole(User.Role role);

    List<User> findByRoleAndEnabledTrue(User.Role role);

    List<User> findByRoleAndEnabledFalse(User.Role role);

    List<User> findByRoleOrderByCreatedAtDesc(User.Role role);


    // ==========================================
    // ADMIN - ALL REGISTERED USERS
    // ==========================================

    List<User> findAllByOrderByCreatedAtDesc();

    List<User> findTop5ByOrderByCreatedAtDesc();

    List<User> findByEnabledFalse();

    List<User> findByEnabledTrue();


    // ==========================================
    // ADMIN - USER STATISTICS
    // ==========================================

    long countByRole(User.Role role);

    long countByEnabledTrue();

    long countByEnabledFalse();

    long countByRoleAndEnabledTrue(User.Role role);

    long countByRoleAndEnabledFalse(User.Role role);


    // ==========================================
    // ADMIN - USER SEARCH
    // ==========================================

    List<User> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String fullName,
            String email
    );

    // Search by role and name/email
    @Query("""
        SELECT u FROM User u
        WHERE u.role = :role
        AND (
            LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
        ORDER BY u.createdAt DESC
    """)
    List<User> searchUsersByRole(
            @Param("role") User.Role role,
            @Param("keyword") String keyword
    );


    // ==========================================
    // LOGIN SECURITY
    // ==========================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.email = :email")
    Optional<User> findByEmailForUpdate(
            @Param("email") String email
    );

}
