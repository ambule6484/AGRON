
package com.agron.config;

import com.agron.service.CustomUserDetailsService;
import com.agron.service.LoginAttemptService;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final LoginAttemptService loginAttemptService;

    public SecurityConfig(
            CustomUserDetailsService userDetailsService,
            LoginAttemptService loginAttemptService) {

        this.userDetailsService = userDetailsService;
        this.loginAttemptService = loginAttemptService;
    }

    // ==========================================
    // PASSWORD ENCODER
    // ==========================================

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ==========================================
    // AUTHENTICATION PROVIDER
    // ==========================================

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

    // ==========================================
    // ROLE-BASED LOGIN SUCCESS HANDLER
    // ==========================================

    @Bean
    public AuthenticationSuccessHandler roleBasedSuccessHandler() {

        return (request, response, authentication) -> {

            String email = authentication.getName();

            // Reset failed login attempts after successful login
            loginAttemptService.resetAttempts(email);

            String contextPath = request.getContextPath();

            boolean isAdmin = authentication.getAuthorities()
                    .stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            boolean isFarmer = authentication.getAuthorities()
                    .stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_FARMER"));

            boolean isExpert = authentication.getAuthorities()
                    .stream()
                    .anyMatch(a -> a.getAuthority()
                            .equals("ROLE_AGRICULTURE_EXPERT"));

            boolean isSeller = authentication.getAuthorities()
                    .stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_SELLER"));

            boolean isBuyer = authentication.getAuthorities()
                    .stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_BUYER"));

            boolean isUser = authentication.getAuthorities()
                    .stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_USER"));

            // Redirect according to account role

            if (isAdmin) {

                response.sendRedirect(contextPath + "/admin/dashboard");

            } else if (isFarmer) {

                response.sendRedirect(contextPath + "/farmer/dashboard");

            } else if (isExpert) {

                response.sendRedirect(contextPath + "/expert/dashboard");

            } else if (isSeller) {

                response.sendRedirect(contextPath + "/seller/dashboard");

            } else if (isBuyer) {

                response.sendRedirect(contextPath + "/buyer/dashboard");

            } else if (isUser) {

                response.sendRedirect(contextPath + "/user/dashboard");

            } else {

                response.sendRedirect(contextPath + "/login?error=role");
            }
        };
    }

    // ==========================================
    // MAIN SECURITY FILTER CHAIN
    // ==========================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        HttpSessionCsrfTokenRepository csrfRepository =
                new HttpSessionCsrfTokenRepository();

        http

            // ==================================
            // CSRF PROTECTION
            // ==================================

            .csrf(csrf -> csrf
                    .csrfTokenRepository(csrfRepository)
            )

            // ==================================
            // AUTHENTICATION PROVIDER
            // ==================================

            .authenticationProvider(authenticationProvider())

            // ==================================
            // AUTHORIZATION / ROLE PERMISSIONS
            // ==================================

            .authorizeHttpRequests(auth -> auth

                    // Allow error dispatch
                    .dispatcherTypeMatchers(
                            DispatcherType.ERROR
                    ).permitAll()

                    // Public pages
                    .requestMatchers(
                            "/",
                            "/entry",
                            "/loading",
                            "/login",
                            "/register",
                            "/forgot-password",
                            "/reset-password",
                            "/error",
                            "/favicon.ico"
                    ).permitAll()

                    // Public static resources
                    .requestMatchers(
                            "/css/**",
                            "/js/**",
                            "/images/**",
                            "/webjars/**",
                            "/fonts/**"
                    ).permitAll()

                    // ADMIN
                    .requestMatchers("/admin/**")
                    .hasRole("ADMIN")

                    // FARMER
                    .requestMatchers("/farmer/**")
                    .hasRole("FARMER")

                    // AGRICULTURE EXPERT
                    .requestMatchers("/expert/**")
                    .hasRole("AGRICULTURE_EXPERT")

                    // SELLER
                    .requestMatchers("/seller/**")
                    .hasRole("SELLER")

                    // BUYER
                    .requestMatchers("/buyer/**")
                    .hasRole("BUYER")

                    // LEGACY USER
                    .requestMatchers("/user/**")
                    .hasRole("USER")

                    // Marketplace access
                    .requestMatchers("/marketplace/**")
                    .authenticated()

                    // Contact support
                    .requestMatchers("/contact/**")
                    .authenticated()

                    // All remaining requests require login
                    .anyRequest().authenticated()
            )

            // ==================================
            // LOGIN CONFIGURATION
            // ==================================

            .formLogin(form -> form

                    .loginPage("/login")

                    .loginProcessingUrl("/login")

                    .usernameParameter("email")

                    .passwordParameter("password")

                    .successHandler(roleBasedSuccessHandler())

                    // LOGIN FAILURE HANDLER
                    .failureHandler((request, response, exception) -> {

                        String email = request.getParameter("email");

                        // Account already locked
                        if (exception instanceof LockedException) {

                            response.sendRedirect(
                                    request.getContextPath()
                                    + "/login?locked=true"
                            );

                            return;
                        }

                        // Incorrect password
                        if (exception instanceof BadCredentialsException
                                && email != null
                                && !email.isBlank()) {

                            loginAttemptService.recordFailedAttempt(email);

                            // Check account lock status
                            if (loginAttemptService.isLocked(email)) {

                                response.sendRedirect(
                                        request.getContextPath()
                                        + "/login?locked=true"
                                );

                                return;
                            }

                            // Remaining attempts
                            int remaining =
                                    loginAttemptService.getRemainingAttempts(email);

                            response.sendRedirect(
                                    request.getContextPath()
                                    + "/login?error=true&attempts="
                                    + remaining
                            );

                            return;
                        }

                        // Other authentication failures
                        response.sendRedirect(
                                request.getContextPath()
                                + "/login?error=true"
                        );
                    })

                    .permitAll()
            )

            // ==================================
            // REMEMBER ME
            // ==================================

            .rememberMe(remember -> remember

                    .key("agron-remember-me-key-change-this")

                    .rememberMeParameter("remember-me")

                    .tokenValiditySeconds(7 * 24 * 60 * 60)

                    .userDetailsService(userDetailsService)
            )

            // ==================================
            // LOGOUT CONFIGURATION
            // ==================================

            .logout(logout -> logout

                    .logoutUrl("/logout")

                    .logoutSuccessUrl("/login?logout=true")

                    .invalidateHttpSession(true)

                    .clearAuthentication(true)

                    .deleteCookies(
                            "JSESSIONID",
                            "remember-me"
                    )

                    .permitAll()
            )

            // ==================================
            // SESSION MANAGEMENT
            // ==================================

            .sessionManagement(session -> session

                    // Session fixation protection
                    .sessionFixation(fixation ->
                            fixation.migrateSession()
                    )

                    // Only one active session per user
                    .maximumSessions(1)

                    .maxSessionsPreventsLogin(false)
            );

        return http.build();
    }
}
