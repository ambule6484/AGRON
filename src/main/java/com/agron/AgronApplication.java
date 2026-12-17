
package com.agron;

import com.agron.entity.User;
import com.agron.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;





@SpringBootApplication
public class AgronApplication {

    // Default Admin Login Credentials
    private static final String ADMIN_NAME = "Agron Administrator";
    private static final String ADMIN_EMAIL = "admin@agron.com";
    private static final String ADMIN_PASSWORD = "Admin@123";

    public static void main(String[] args) {
        SpringApplication.run(AgronApplication.class, args);
    }

    // Automatically create Admin account when application starts
    @Bean
    public CommandLineRunner createDefaultAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (userRepository.findByEmail(ADMIN_EMAIL).isPresent()) {

                System.out.println("Default Admin account already exists.");

            } else {

                User admin = new User();

                admin.setFullName(ADMIN_NAME);
                admin.setEmail(ADMIN_EMAIL);
                admin.setPassword(
                        passwordEncoder.encode(ADMIN_PASSWORD)
                );
                admin.setRole(User.Role.ADMIN);
                admin.setEnabled(true);

                userRepository.save(admin);

                System.out.println("==================================");
                System.out.println("DEFAULT ADMIN CREATED SUCCESSFULLY");
                System.out.println("Admin Email: " + ADMIN_EMAIL);
                System.out.println("Admin Password: " + ADMIN_PASSWORD);
                System.out.println("==================================");
            }
        };
    }
}
