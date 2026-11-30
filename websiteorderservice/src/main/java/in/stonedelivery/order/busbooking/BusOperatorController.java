
package in.stonedelivery.order.busbooking;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bus/operators")
public class BusOperatorController {

    private final BusOperatorRepository repository;

    public BusOperatorController(BusOperatorRepository repository) {
        this.repository = repository;
    }

    // OPERATOR REGISTRATION
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody BusOperator request,
            Authentication authentication) {

        if (!isAuthenticated(authentication)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please login before registering as a bus operator.");
        }

        if (request == null
                || blank(request.getOwnerName())
                || blank(request.getBusinessName())
                || blank(request.getPhone())) {

            return ResponseEntity.badRequest()
                    .body("Owner name, business name and phone are required.");
        }

        String email = authentication.getName()
                .trim().toLowerCase(Locale.ROOT);

        if (repository.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("An operator application already exists for this account.");
        }

        BusOperator operator = new BusOperator();

        operator.setOwnerName(request.getOwnerName().trim());
        operator.setBusinessName(request.getBusinessName().trim());
        operator.setEmail(email);
        operator.setPhone(request.getPhone().trim());
        operator.setRegistrationNumber(request.getRegistrationNumber());
        operator.setAddress(request.getAddress());
        operator.setCity(request.getCity());
        operator.setState(request.getState());

        // Never accept approval status or active status from the client.
        operator.setApprovalStatus("PENDING");
        operator.setActive(true);
        operator.setCreatedAt(Instant.now());
        operator.setUpdatedAt(Instant.now());

        BusOperator saved = repository.save(operator);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // VIEW MY OPERATOR APPLICATION
    @GetMapping("/me")
    public ResponseEntity<?> getMyApplication(
            Authentication authentication) {

        if (!isAuthenticated(authentication)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Login required.");
        }

        BusOperator operator = repository.findByEmail(
                authentication.getName().trim().toLowerCase(Locale.ROOT));

        if (operator == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No operator application found.");
        }

        return ResponseEntity.ok(operator);
    }

    // ADMIN: VIEW PENDING APPLICATIONS
    @GetMapping("/admin/pending")
    public ResponseEntity<?> getPendingApplications(
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Administrator access required.");
        }

        List<BusOperator> pending =
                repository.findByApprovalStatus("PENDING");

        return ResponseEntity.ok(pending);
    }

    // ADMIN: APPROVE OPERATOR
    @PutMapping("/admin/{operatorId}/approve")
    public ResponseEntity<?> approve(
            @PathVariable String operatorId,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Administrator access required.");
        }

        BusOperator operator = repository.findById(operatorId)
                .orElse(null);

        if (operator == null) {
            return ResponseEntity.notFound().build();
        }

        operator.setApprovalStatus("APPROVED");
        operator.setActive(true);
        operator.setApprovedAt(Instant.now());
        operator.setUpdatedAt(Instant.now());
        operator.setAdminRemarks("Approved by HEMANTH administrator.");

        return ResponseEntity.ok(repository.save(operator));
    }

    // ADMIN: REJECT OPERATOR
    @PutMapping("/admin/{operatorId}/reject")
    public ResponseEntity<?> reject(
            @PathVariable String operatorId,
            @RequestParam(defaultValue = "Application rejected by administrator.")
            String reason,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Administrator access required.");
        }

        BusOperator operator = repository.findById(operatorId)
                .orElse(null);

        if (operator == null) {
            return ResponseEntity.notFound().build();
        }

        operator.setApprovalStatus("REJECTED");
        operator.setActive(false);
        operator.setAdminRemarks(reason);
        operator.setUpdatedAt(Instant.now());

        return ResponseEntity.ok(repository.save(operator));
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)
                && authentication.getName() != null
                && !authentication.getName().isBlank();
    }

    private boolean isAdmin(Authentication authentication) {
        return isAuthenticated(authentication)
                && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ADMIN"));
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
