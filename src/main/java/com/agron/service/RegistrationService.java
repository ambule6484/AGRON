
package com.agron.service;

import com.agron.dto.RegistrationForm;
import com.agron.entity.User;
import com.agron.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registerUser(RegistrationForm form) {

        String fullName = form.getFullName() == null
                ? ""
                : form.getFullName().trim();

        String email = form.getEmail() == null
                ? ""
                : form.getEmail().trim().toLowerCase(Locale.ROOT);

        String mobile = form.getMobileNumber() == null
                ? ""
                : form.getMobileNumber().trim();

        String password = form.getPassword();

        // Full name validation
        if (fullName.isBlank() || fullName.length() > 100) {
            throw new IllegalArgumentException(
                    "Please enter a valid full name."
            );
        }

        // Email validation
        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }

        if (email.length() > 150) {
            throw new IllegalArgumentException(
                    "Email address is too long."
            );
        }

        // Duplicate email check
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "This email address is already registered."
            );
        }

        // Mobile number validation
        if (!mobile.isEmpty() && !mobile.matches("[0-9]{10}")) {
            throw new IllegalArgumentException(
                    "Mobile number must contain exactly 10 digits."
            );
        }

        // Duplicate mobile check
        if (!mobile.isEmpty()
                && userRepository.existsByMobileNumber(mobile)) {

            throw new IllegalArgumentException(
                    "This mobile number is already registered."
            );
        }

        // Password validation
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        // BCrypt supports a maximum of 72 password bytes
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Password is too long. Please use a shorter password."
            );
        }

        // Role validation
        User.Role selectedRole;

        if ("FARMER".equalsIgnoreCase(form.getRole())) {

            selectedRole = User.Role.FARMER;

        } else if ("USER".equalsIgnoreCase(form.getRole())) {

            selectedRole = User.Role.USER;

        } else {

            // Never allow public ADMIN registration
            throw new IllegalArgumentException(
                    "Please select a valid account type."
            );
        }

        // Create database entity
        User user = new User();

        user.setFullName(fullName);
        user.setEmail(email);

        // Store null instead of an empty string for optional mobile
        user.setMobileNumber(
                mobile.isEmpty() ? null : mobile
        );

        // Encrypt password before saving
        user.setPassword(
                passwordEncoder.encode(password)
        );

        // Assign selected role
        user.setRole(selectedRole);

        user.setEnabled(true);
        user.setFailedAttempts(0);
        user.setLockTime(null);

        // Save user in MySQL
        userRepository.save(user);
    }
}
