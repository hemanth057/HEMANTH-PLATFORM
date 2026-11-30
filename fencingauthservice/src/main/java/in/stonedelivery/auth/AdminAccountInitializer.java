
package in.stonedelivery.auth;

import java.time.Instant;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminAccountInitializer implements CommandLineRunner {

    private final AuthUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Value("${HEMANTH_ADMIN_EMAIL:${app.admin.email:}}")
    private String adminEmail;

    @Value("${HEMANTH_ADMIN_PASSWORD:${app.admin.password:}}")
    private String adminPassword;

    public AdminAccountInitializer(
            AuthUserRepository repository,
            PasswordEncoder passwordEncoder) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        // Do not create an administrator without an explicitly
        // configured email address and password.
        if (adminEmail == null || adminEmail.isBlank()
                || adminPassword == null || adminPassword.isBlank()) {

            System.out.println(
                    "Admin initialization skipped. "
                    + "Configure HEMANTH_ADMIN_EMAIL and "
                    + "HEMANTH_ADMIN_PASSWORD to initialize an admin account."
            );
            return;
        }

        String normalizedEmail = adminEmail
                .trim()
                .toLowerCase(Locale.ROOT);

        // Do not overwrite an existing account.
        if (repository.existsByEmail(normalizedEmail)) {

            System.out.println(
                    "Admin initialization skipped. "
                    + "An account already exists for the configured admin email."
            );
            return;
        }

        AuthUser admin = new AuthUser();

        admin.setFullName("HEMANTH Administrator");
        admin.setEmail(normalizedEmail);
        admin.setPasswordHash(
                passwordEncoder.encode(adminPassword)
        );
        admin.setRole("ADMIN");
        admin.setCreatedAt(Instant.now());

        repository.save(admin);

        System.out.println(
                "Initial administrator account created successfully."
        );
    }
}
