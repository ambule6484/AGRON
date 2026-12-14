
package com.agron.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    // ==========================================
    // PRIMARY KEY
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // ==========================================
    // USER INFORMATION
    // ==========================================

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(unique = true, length = 10)
    private String mobileNumber;


    // ==========================================
    // USER ROLE
    // ==========================================

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 30)
    private Role role;

    public enum Role {
        ADMIN,
        FARMER,
        AGRICULTURE_EXPERT,
        SELLER,
        BUYER,
        USER
    }


    // ==========================================
    // ACCOUNT STATUS
    // ==========================================

    @Column(nullable = false)
    private boolean enabled = true;


    // ==========================================
    // REGISTRATION INFORMATION
    // ==========================================

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;


    // ==========================================
    // LOGIN SECURITY
    // ==========================================

    @Column(nullable = false)
    private int failedAttempts = 0;

    private LocalDateTime lockTime;


    // ==========================================
    // CONSTRUCTORS
    // ==========================================

    public User() {
    }


    // ==========================================
    // AUTOMATIC REGISTRATION DATE
    // ==========================================

    @PrePersist
    protected void onCreate() {

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }


    // ==========================================
    // GETTERS AND SETTERS
    // ==========================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    // Full Name

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }


    // Compatibility getter for templates using user.name

    public String getName() {
        return fullName;
    }

    public void setName(String name) {
        this.fullName = name;
    }


    // Email

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    // Password

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }


    // Mobile Number

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }


    // Role

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }


    // Account Status

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }


    // Registration Date

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


    // Failed Login Attempts

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public void setFailedAttempts(int failedAttempts) {
        this.failedAttempts = failedAttempts;
    }


    // Account Lock Time

    public LocalDateTime getLockTime() {
        return lockTime;
    }

    public void setLockTime(LocalDateTime lockTime) {
        this.lockTime = lockTime;
    }

}
