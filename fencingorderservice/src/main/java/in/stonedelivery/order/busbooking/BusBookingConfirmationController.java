
package in.stonedelivery.order.busbooking;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/bus/bookings")
public class BusBookingConfirmationController {

    private final BusBookingConfirmationService confirmationService;
    private final String internalServiceKey;

    public BusBookingConfirmationController(
            BusBookingConfirmationService confirmationService,
            @Value("${app.internal.service-key}") String internalServiceKey) {

        this.confirmationService = confirmationService;
        this.internalServiceKey = internalServiceKey;
    }

    @PostMapping("/confirm-payment")
    public ResponseEntity<Map<String, Object>> confirmPayment(
            @RequestHeader(
                    value = "X-Internal-Service-Key",
                    required = false
            ) String suppliedKey,
            @RequestBody ConfirmationRequest request) {

        /*
         * Authenticate the calling internal service.
         */
        if (!isValidInternalKey(suppliedKey)) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "success", false,
                            "message", "Invalid internal service credentials."
                    ));
        }

        try {

            if (request == null) {
                throw new IllegalArgumentException(
                        "Payment confirmation request is required."
                );
            }

            BusBooking booking =
                    confirmationService.confirmBooking(
                            request.bookingReference(),
                            request.amountPaise()
                    );

            Map<String, Object> response = new LinkedHashMap<>();

            response.put("success", true);
            response.put("bookingReference",
                    booking.getBookingReference());
            response.put("bookingStatus",
                    booking.getBookingStatus());
            response.put("paymentStatus",
                    booking.getPaymentStatus());
            response.put("supplierStatus",
                    booking.getSupplierStatus());
            response.put("tripId", booking.getTripId());
            response.put("seatNumbers", booking.getSeatNumbers());
            response.put("totalFarePaise",
                    booking.getTotalFarePaise());
            response.put("currency", booking.getCurrency());

            response.put(
                    "message",
                    "Development payment confirmation completed. Supplier ticket confirmation is still pending."
            );

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException exception) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "success", false,
                            "message", exception.getMessage()
                    ));

        } catch (IllegalStateException exception) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "success", false,
                            "message", exception.getMessage()
                    ));
        }
    }

    private boolean isValidInternalKey(String suppliedKey) {

        if (suppliedKey == null || suppliedKey.isBlank()
                || internalServiceKey == null
                || internalServiceKey.isBlank()) {
            return false;
        }

        return MessageDigest.isEqual(
                internalServiceKey.getBytes(StandardCharsets.UTF_8),
                suppliedKey.getBytes(StandardCharsets.UTF_8)
        );
    }

    public record ConfirmationRequest(
            String bookingReference,
            long amountPaise
    ) {
    }
}
