package in.stonedelivery.product;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/profile")
public class CustomerProfileController {

    private final CustomerProfileRepository profileRepository;

    public CustomerProfileController(
            CustomerProfileRepository profileRepository) {

        this.profileRepository = profileRepository;
    }

    @GetMapping
    public ResponseEntity<?> getProfile(
            Authentication authentication) {

        if (authentication == null
                || authentication.getName() == null
                || authentication.getName().trim().isEmpty()) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("User is not logged in.");
        }

        String email = authentication.getName()
                .trim()
                .toLowerCase();

        CustomerProfile profile =
                profileRepository.findByEmail(email);

        if (profile == null) {

            profile = new CustomerProfile(email);

            profile.setFullName("");
            profile.setMobile("");
            profile.setDateOfBirth("");
            profile.setGender("");
            profile.setProfileImage("");

            profileRepository.save(profile);
        }

        return ResponseEntity.ok(profile);
    }

    @PutMapping
    public ResponseEntity<?> updateProfile(
            Authentication authentication,
            @RequestBody CustomerProfile request) {

        if (authentication == null
                || authentication.getName() == null
                || authentication.getName().trim().isEmpty()) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("User is not logged in.");
        }

        String email = authentication.getName()
                .trim()
                .toLowerCase();

        CustomerProfile profile =
                profileRepository.findByEmail(email);

        if (profile == null) {
            profile = new CustomerProfile(email);
        }

        profile.setFullName(
                safe(request.getFullName()));

        profile.setMobile(
                safe(request.getMobile()));

        profile.setDateOfBirth(
                safe(request.getDateOfBirth()));

        profile.setGender(
                safe(request.getGender()));

        profile.setProfileImage(
                safe(request.getProfileImage()));

        if (profile.getCreatedAt() == null) {
            profile.setCreatedAt(Instant.now());
        }

        profile.setUpdatedAt(Instant.now());

        CustomerProfile saved =
                profileRepository.save(profile);

        return ResponseEntity.ok(saved);
    }

    private String safe(String value) {

        if (value == null) {
            return "";
        }

        return value.trim();
    }
}