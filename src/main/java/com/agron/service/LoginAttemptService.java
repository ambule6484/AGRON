
package com.agron.service;

import com.agron.entity.User;
import com.agron.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 3;
    private static final int LOCK_DURATION_MINUTES = 5;

    private final UserRepository userRepository;

    public LoginAttemptService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Check whether account is locked
    @Transactional
    public boolean isLocked(String email) {

        Optional<User> optionalUser =
                userRepository.findByEmailForUpdate(email);

        if (optionalUser.isEmpty()) {
            return false;
        }

        User user = optionalUser.get();

        if (user.getLockTime() == null) {
            return false;
        }

        LocalDateTime unlockTime =
                user.getLockTime().plusMinutes(LOCK_DURATION_MINUTES);

        if (LocalDateTime.now().isBefore(unlockTime)) {
            return true;
        }

        // Automatically unlock after 5 minutes
        user.setFailedAttempts(0);
        user.setLockTime(null);

        userRepository.save(user);

        return false;
    }

    // Record incorrect password
    @Transactional
    public void recordFailedAttempt(String email) {

        Optional<User> optionalUser =
                userRepository.findByEmailForUpdate(email);

        if (optionalUser.isEmpty()) {
            return;
        }

        User user = optionalUser.get();

        // Do not increase attempts while already locked
        if (user.getLockTime() != null) {

            LocalDateTime unlockTime =
                    user.getLockTime().plusMinutes(LOCK_DURATION_MINUTES);

            if (LocalDateTime.now().isBefore(unlockTime)) {
                return;
            }

            // Previous lock expired
            user.setFailedAttempts(0);
            user.setLockTime(null);
        }

        user.setFailedAttempts(user.getFailedAttempts() + 1);

        if (user.getFailedAttempts() >= MAX_ATTEMPTS) {
            user.setLockTime(LocalDateTime.now());
        }

        userRepository.save(user);
    }

    // Reset after successful login
    @Transactional
    public void resetAttempts(String email) {

        userRepository.findByEmailForUpdate(email)
                .ifPresent(user -> {
                    user.setFailedAttempts(0);
                    user.setLockTime(null);
                    userRepository.save(user);
                });
    }

    // Get remaining attempts
    @Transactional(readOnly = true)
    public int getRemainingAttempts(String email) {

        return userRepository.findByEmail(email)
                .map(user -> Math.max(
                        0,
                        MAX_ATTEMPTS - user.getFailedAttempts()
                ))
                .orElse(MAX_ATTEMPTS);
    }
}
