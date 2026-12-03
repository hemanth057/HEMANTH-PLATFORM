
package in.stonedelivery.auth;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            AuthUserRepository repository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // CUSTOMER REGISTRATION
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(
            @Valid @RequestBody RegisterRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (repository.existsByEmail(email)) {
            Map<String, String> error = new LinkedHashMap<>();
            error.put("error", "This email is already registered.");

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(error);
        }

        AuthUser user = new AuthUser();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword()));
        user.setRole("CUSTOMER");
        user.setCreatedAt(Instant.now());

        AuthUser savedUser = repository.save(user);

        Map<String, String> response = new LinkedHashMap<>();
        response.put("id", savedUser.getId());
        response.put("fullName", savedUser.getFullName());
        response.put("email", savedUser.getEmail());
        response.put("role", savedUser.getRole());
        response.put("message", "Registration successful.");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // CUSTOMER LOGIN - RETURNS A JWT ACCESS TOKEN
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody LoginRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        AuthUser user = repository.findByEmail(email)
                .orElse(null);

        if (user == null
                || !passwordEncoder.matches(
                        request.getPassword(),
                        user.getPasswordHash())) {

            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", "Invalid email or password.");

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(error);
        }

        String token = jwtService.generateToken(user);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("accessToken", token);
        response.put("tokenType", "Bearer");
        response.put("expiresIn", jwtService.getExpirationSeconds());
        response.put("id", user.getId());
        response.put("fullName", user.getFullName());
        response.put("email", user.getEmail());
        response.put("role", user.getRole());
        response.put("message", "Login successful.");

        return ResponseEntity.ok(response);
    }

    // Lightweight readiness probe. Does not query MongoDB or perform writes.
    @GetMapping("/healthz")
    public ResponseEntity<Map<String, String>> healthz() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("status", "UP");
        return ResponseEntity.ok(response);
    }

    // PROTECTED ENDPOINT - REQUIRES A VALID JWT
    @GetMapping("/me")
    public ResponseEntity<Map<String, String>> me(
            Authentication authentication) {

        Map<String, String> response = new LinkedHashMap<>();
        response.put("email", authentication.getName());
        response.put("message", "JWT authentication successful.");

        return ResponseEntity.ok(response);
    }

    // ADMIN-ONLY TEST ENDPOINT
    @GetMapping("/admin-test")
    public ResponseEntity<Map<String, String>> adminTest() {

        Map<String, String> response = new LinkedHashMap<>();
        response.put("message", "Admin access granted.");

        return ResponseEntity.ok(response);
    }
}
