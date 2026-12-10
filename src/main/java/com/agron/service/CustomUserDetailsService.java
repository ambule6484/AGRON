
package com.agron.service;

import com.agron.entity.User;
import com.agron.entity.User.Role;
import com.agron.repository.UserRepository;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Locale;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final LoginAttemptService loginAttemptService;

    public CustomUserDetailsService(
            UserRepository userRepository,
            LoginAttemptService loginAttemptService) {

        this.userRepository = userRepository;
        this.loginAttemptService = loginAttemptService;
    }

    // ==========================================
    // LOAD USER BY EMAIL
    // ==========================================

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        if (email == null || email.isBlank()) {
            throw new UsernameNotFoundException(
                    "Invalid email or password"
            );
        }

        // Normalize email
        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        // Find user in database
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Invalid email or password"
                        )
                );

        // Check account lock status
        boolean locked = loginAttemptService.isLocked(normalizedEmail);

        // Get user role
        Role role = user.getRole();

        if (role == null) {
            throw new UsernameNotFoundException(
                    "Invalid account role"
            );
        }

        // Convert role into Spring Security authority
        String authority = "ROLE_" + role.name();

        // Return authenticated user details
        return new org.springframework.security.core.userdetails.User(

                user.getEmail(),

                user.getPassword(),

                user.isEnabled(),

                true,

                true,

                !locked,

                Collections.singletonList(
                        new SimpleGrantedAuthority(authority)
                )
        );
    }
}
