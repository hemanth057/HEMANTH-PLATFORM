package in.stonedelivery.product;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * HEMANTH Customer Identity Controller
 *
 * Purpose:
 * Identify the currently logged-in customer from the JWT.
 *
 * This is the foundation for:
 *
 * Login
 *    ↓
 * JWT
 *    ↓
 * /api/customers/me
 *    ↓
 * Customer Account
 *    ↓
 * Profile / Address / Orders / Cart / Wishlist
 *
 * IMPORTANT:
 * We do not ask the customer to enter a user ID.
 * We use the authenticated JWT identity.
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerMeController {

    /**
     * Returns the currently authenticated customer.
     *
     * GET:
     *
     * /api/customers/me
     *
     * The JWT authentication filter already runs before
     * this controller.
     */
    @GetMapping("/me")
    public ResponseEntity<?> getMyCustomerAccount(
            Authentication authentication) {

        /*
         * ---------------------------------------------------------
         * SECURITY CHECK
         * ---------------------------------------------------------
         *
         * If there is no authenticated user, do not expose
         * customer information.
         */
        if (authentication == null
                || authentication.getName() == null
                || authentication.getName().trim().isEmpty()) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("User is not logged in.");
        }

        /*
         * ---------------------------------------------------------
         * JWT IDENTITY
         * ---------------------------------------------------------
         *
         * In the existing HEMANTH authentication flow,
         * Authentication.getName() represents the logged-in
         * user's identity.
         *
         * We normalize it because email addresses are
         * case-insensitive for our application account lookup.
         */
        String email =
                authentication.getName()
                        .trim()
                        .toLowerCase();

        /*
         * ---------------------------------------------------------
         * CUSTOMER RESPONSE
         * ---------------------------------------------------------
         *
         * We intentionally return a small response.
         *
         * Do NOT return the JWT.
         * Do NOT return passwords.
         * Do NOT return authentication secrets.
         *
         * More customer profile fields will be added later
         * when we introduce the persistent customer profile.
         */
        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "authenticated",
                true);

        response.put(
                "email",
                email);

        response.put(
                "role",
                "CUSTOMER");

        response.put(
                "platform",
                "HEMANTH");

        response.put(
                "message",
                "Customer identity loaded successfully.");

        return ResponseEntity.ok(response);
    }
}