package in.stonedelivery.product;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movie-bookings")
public class MovieBookingController {

    private final MovieBookingService service;
    private final String internalKey;

    public MovieBookingController(
            MovieBookingService service,
            @Value("${app.internal.service-key:}")
            String internalKey) {

        this.service = service;
        this.internalKey = internalKey;
    }

    @PostMapping("/reserve")
    public ResponseEntity<?> reserve(
            @RequestBody ReserveRequest request,
            Authentication auth) {

        if (email(auth) == null) {
            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in before reserving seats.");
        }

        try {
            MovieBooking booking = service.reserveSeats(
                    request == null ? null : request.showId(),
                    request == null ? null : request.selectedSeats(),
                    email(auth));

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(booking);

        } catch (IllegalArgumentException ex) {
            return error(HttpStatus.BAD_REQUEST, ex.getMessage());

        } catch (IllegalStateException ex) {
            return error(HttpStatus.CONFLICT, ex.getMessage());

        } catch (ArithmeticException ex) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    "Booking total is invalid.");
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> mine(Authentication auth) {

        if (email(auth) == null) {
            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in.");
        }

        return ResponseEntity.ok(
                service.getMyBookings(email(auth)));
    }

    @GetMapping("/availability/{showId}")
    public ResponseEntity<?> availability(
            @PathVariable String showId) {

        try {
            return ResponseEntity.ok(
                    Map.of(
                            "showId", showId,
                            "unavailableSeats",
                            service.getUnavailableSeats(showId)));

        } catch (IllegalArgumentException ex) {
            return error(
                    HttpStatus.NOT_FOUND,
                    ex.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(
            @PathVariable String id,
            Authentication auth) {

        if (email(auth) == null) {
            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in.");
        }

        try {
            MovieBooking booking =
                    service.getBookingById(id);

            if (!email(auth).equalsIgnoreCase(
                    booking.getCustomerEmail())) {

                return error(
                        HttpStatus.FORBIDDEN,
                        "You cannot access this booking.");
            }

            return ResponseEntity.ok(booking);

        } catch (IllegalArgumentException ex) {
            return error(
                    HttpStatus.NOT_FOUND,
                    ex.getMessage());
        }
    }

    @PostMapping("/{id}/demo-payment")
    public ResponseEntity<?> demoPayment(@PathVariable String id, Authentication auth) {
        if (email(auth) == null) {
            return error(HttpStatus.UNAUTHORIZED, "Please log in.");
        }
        try {
            MovieBooking booking = service.confirmDemoPayment(id, email(auth));
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "bookingId", booking.getId(),
                    "bookingNumber", booking.getBookingNumber(),
                    "bookingStatus", booking.getBookingStatus(),
                    "paymentStatus", booking.getPaymentStatus(),
                    "demoPayment", true));
        } catch (SecurityException ex) {
            return error(HttpStatus.FORBIDDEN, ex.getMessage());
        } catch (IllegalArgumentException ex) {
            return error(HttpStatus.NOT_FOUND, ex.getMessage());
        } catch (IllegalStateException ex) {
            return error(HttpStatus.CONFLICT, ex.getMessage());
        }
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancel(
            @PathVariable String id,
            Authentication auth) {

        if (email(auth) == null) {
            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in.");
        }

        try {
            return ResponseEntity.ok(
                    service.cancelPendingBooking(
                            id, email(auth)));

        } catch (SecurityException ex) {
            return error(
                    HttpStatus.FORBIDDEN,
                    ex.getMessage());

        } catch (IllegalArgumentException ex) {
            return error(
                    HttpStatus.NOT_FOUND,
                    ex.getMessage());

        } catch (IllegalStateException ex) {
            return error(
                    HttpStatus.CONFLICT,
                    ex.getMessage());
        }
    }

    @GetMapping("/internal/{id}/payment-details")
    public ResponseEntity<?> internalPaymentDetails(
            @PathVariable String id,
            @RequestHeader(
                    value = "X-Internal-Service-Key",
                    required = false)
            String key) {

        if (!validInternalKey(key)) {
            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid service credentials.");
        }

        try {
            MovieBooking booking =
                    service.getInternalBooking(id);

            return ResponseEntity.ok(
                    Map.of(
                            "success", true,
                            "bookingId", booking.getId(),
                            "bookingReference",
                            booking.getBookingNumber(),
                            "customerEmail",
                            booking.getCustomerEmail(),
                            "amountPaise",
                            booking.getTotalAmountPaise(),
                            "currency", "INR",
                            "bookingStatus",
                            booking.getBookingStatus()));

        } catch (IllegalArgumentException ex) {
            return error(
                    HttpStatus.NOT_FOUND,
                    ex.getMessage());
        }
    }

    @PostMapping("/internal/{id}/razorpay-order")
    public ResponseEntity<?> saveOrder(
            @PathVariable String id,
            @RequestBody Map<String, String> body,
            @RequestHeader(
                    value = "X-Internal-Service-Key",
                    required = false)
            String key) {

        if (!validInternalKey(key)) {
            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid service credentials.");
        }

        try {
            MovieBooking booking =
                    service.saveRazorpayOrder(
                            id,
                            body.get("razorpayOrderId"));

            return ResponseEntity.ok(
                    Map.of(
                            "success", true,
                            "bookingId", booking.getId()));

        } catch (IllegalArgumentException ex) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    ex.getMessage());

        } catch (IllegalStateException ex) {
            return error(
                    HttpStatus.CONFLICT,
                    ex.getMessage());
        }
    }

    @PostMapping("/internal/{id}/razorpay-confirmation")
    public ResponseEntity<?> confirmPayment(
            @PathVariable String id,
            @RequestBody ConfirmationRequest request,
            @RequestHeader(
                    value = "X-Internal-Service-Key",
                    required = false)
            String key) {

        if (!validInternalKey(key)) {
            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid service credentials.");
        }

        try {
            MovieBooking booking =
                    service.confirmPayment(
                            id,
                            request.razorpayOrderId(),
                            request.razorpayPaymentId(),
                            request.amountPaise(),
                            request.currency());

            return ResponseEntity.ok(
                    Map.of(
                            "success", true,
                            "bookingId", booking.getId(),
                            "bookingNumber",
                            booking.getBookingNumber(),
                            "bookingStatus",
                            booking.getBookingStatus(),
                            "paymentStatus",
                            booking.getPaymentStatus()));

        } catch (IllegalArgumentException ex) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    ex.getMessage());

        } catch (IllegalStateException ex) {
            return error(
                    HttpStatus.CONFLICT,
                    ex.getMessage());
        }
    }

    private boolean validInternalKey(String key) {
        return internalKey != null
                && !internalKey.isBlank()
                && internalKey.equals(key);
    }

    private String email(Authentication auth) {
        return auth == null
                || !auth.isAuthenticated()
                || auth.getName() == null
                ? null
                : auth.getName().trim().toLowerCase();
    }

    private ResponseEntity<Map<String, Object>> error(
            HttpStatus status,
            String message) {

        return ResponseEntity
                .status(status)
                .body(
                        Map.of(
                                "success", false,
                                "message", message));
    }

    public record ReserveRequest(
            String showId,
            List<String> selectedSeats) {
    }

    public record ConfirmationRequest(
            String razorpayOrderId,
            String razorpayPaymentId,
            long amountPaise,
            String currency) {
    }
}