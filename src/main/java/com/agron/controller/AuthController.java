
package com.agron.controller;

import com.agron.entity.User;
import com.agron.entity.User.Role;
import com.agron.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Controller
public class AuthController {

    private static final Logger log =
            LoggerFactory.getLogger(AuthController.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ==========================================
    // CHECK AUTHENTICATION
    // ==========================================

    private boolean isAuthenticated(Authentication authentication) {

        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    // ==========================================
    // ROLE-BASED DASHBOARD REDIRECT
    // ==========================================

    private String getDashboardRedirect(Authentication authentication) {

        if (!isAuthenticated(authentication)) {
            return "redirect:/login";
        }

        for (GrantedAuthority authority : authentication.getAuthorities()) {

            String role = authority.getAuthority();

            switch (role) {

                case "ROLE_ADMIN":
                    return "redirect:/admin/dashboard";

                case "ROLE_FARMER":
                    return "redirect:/farmer/dashboard";

                case "ROLE_AGRICULTURE_EXPERT":
                    return "redirect:/expert/dashboard";

                case "ROLE_SELLER":
                    return "redirect:/seller/dashboard";

                case "ROLE_BUYER":
                    return "redirect:/buyer/dashboard";

                case "ROLE_USER":
                    return "redirect:/user/dashboard";

                default:
                    break;
            }
        }

        return "redirect:/login?error=role";
    }

    // ==========================================
    // HOME PAGE
    // ==========================================

    @GetMapping("/")
    public String home(Authentication authentication) {

        if (isAuthenticated(authentication)) {
            return getDashboardRedirect(authentication);
        }

        return "auth/entry";
    }

    // ==========================================
    // LOADING PAGE
    // ==========================================

    @GetMapping("/loading")
    public String loadingPage(Authentication authentication) {

        if (isAuthenticated(authentication)) {
            return getDashboardRedirect(authentication);
        }

        return "auth/loading";
    }

    // ==========================================
    // LOGIN PAGE
    // ==========================================

    @GetMapping("/login")
    public String loginPage(
            Authentication authentication,
            HttpServletRequest request) {

        // Redirect authenticated users to their dashboard
        if (isAuthenticated(authentication)) {
            return getDashboardRedirect(authentication);
        }

        // Create session before Thymeleaf renders the page.
        // This allows Spring Security to save the CSRF token.
        request.getSession(true);

        return "auth/login";
    }

    // ==========================================
    // REGISTRATION PAGE
    // ==========================================

    @GetMapping("/register")
    public String registerPage(
            Model model,
            Authentication authentication) {

        if (isAuthenticated(authentication)) {
            return getDashboardRedirect(authentication);
        }

        if (!model.containsAttribute("user")) {
            model.addAttribute("user", new User());
        }

        return "auth/register";
    }

    // ==========================================
    // REGISTER NEW USER
    // ==========================================

    @PostMapping("/register")
    public String registerUser(
            @ModelAttribute("user") User user,
            @RequestParam("confirmPassword") String confirmPassword,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            // 1. REQUIRED FIELD VALIDATION

            if (user.getFullName() == null
                    || user.getFullName().isBlank()
                    || user.getEmail() == null
                    || user.getEmail().isBlank()
                    || user.getPassword() == null
                    || user.getPassword().isBlank()) {

                model.addAttribute("error",
                        "Please fill in all required fields.");

                return "auth/register";
            }

            String fullName = user.getFullName().trim();

            if (fullName.length() > 100) {

                model.addAttribute("error",
                        "Full name must not exceed 100 characters.");

                return "auth/register";
            }

            // 2. EMAIL VALIDATION

            String email = user.getEmail()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            if (email.length() > 150
                    || !email.matches(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

                model.addAttribute("error",
                        "Please enter a valid email address.");

                return "auth/register";
            }

            if (userRepository.existsByEmail(email)) {

                model.addAttribute("error",
                        "This email address is already registered.");

                return "auth/register";
            }

            // 3. PASSWORD CONFIRMATION

            if (confirmPassword == null
                    || !user.getPassword().equals(confirmPassword)) {

                model.addAttribute("error",
                        "Passwords do not match.");

                return "auth/register";
            }

            String password = user.getPassword();

            if (password.length() < 8) {

                model.addAttribute("error",
                        "Password must contain at least 8 characters.");

                return "auth/register";
            }

            if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

                model.addAttribute("error",
                        "Password is too long. Please use a shorter password.");

                return "auth/register";
            }

            // 4. MOBILE NUMBER VALIDATION

            String mobile = user.getMobileNumber();

            if (mobile != null && !mobile.isBlank()) {

                mobile = mobile.trim();

                if (!mobile.matches("[0-9]{10}")) {

                    model.addAttribute("error",
                            "Mobile number must contain exactly 10 digits.");

                    return "auth/register";
                }

                if (userRepository.existsByMobileNumber(mobile)) {

                    model.addAttribute("error",
                            "This mobile number is already registered.");

                    return "auth/register";
                }

                user.setMobileNumber(mobile);

            } else {

                user.setMobileNumber(null);
            }

            // 5. ROLE VALIDATION
            // Public registration cannot create ADMIN accounts.

            Role selectedRole = user.getRole();

            if (selectedRole != Role.FARMER
                    && selectedRole != Role.AGRICULTURE_EXPERT
                    && selectedRole != Role.SELLER
                    && selectedRole != Role.BUYER) {

                model.addAttribute("error",
                        "Please select a valid account type.");

                return "auth/register";
            }

            // 6. PREPARE USER DATA

            user.setFullName(fullName);
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(password));
            user.setRole(selectedRole);
            user.setEnabled(true);
            user.setFailedAttempts(0);
            user.setLockTime(null);

            // 7. SAVE USER IN DATABASE

            userRepository.save(user);

            log.info("New AGRON account registered with role: {}",
                    selectedRole);

            // 8. SUCCESS MESSAGE

            redirectAttributes.addFlashAttribute(
                    "registrationSuccess",
                    "Registration successful! Your AGRON account has been created. Please login."
            );

            return "redirect:/login";

        } catch (DataIntegrityViolationException exception) {

            log.warn("Duplicate registration data detected.");

            model.addAttribute("error",
                    "Email or mobile number is already registered.");

            return "auth/register";

        } catch (Exception exception) {

            log.error("Registration failed.", exception);

            model.addAttribute("error",
                    "Registration failed. Please try again.");

            return "auth/register";
        }
    }

    // ==========================================
    // DASHBOARD REDIRECT
    // ==========================================

    @GetMapping("/dashboard")
    public String dashboardRedirect(Authentication authentication) {

        return getDashboardRedirect(authentication);
    }
}
