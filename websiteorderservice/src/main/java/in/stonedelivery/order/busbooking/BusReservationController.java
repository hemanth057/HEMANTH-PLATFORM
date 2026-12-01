
package in.stonedelivery.order.busbooking;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bus/bookings")
public class BusReservationController {

    private static final Logger log =
            LoggerFactory.getLogger(BusReservationController.class);

    private final BusReservationService reservationService;
    private final BusBookingRepository bookingRepository;
    private final BusBookingConfirmationService confirmationService;

    public BusReservationController(
            BusReservationService reservationService,
            BusBookingRepository bookingRepository,
            BusBookingConfirmationService confirmationService) {

        this.reservationService = reservationService;
        this.bookingRepository = bookingRepository;
        this.confirmationService = confirmationService;
    }

    @PostMapping("/reserve")
    public ResponseEntity<?> reserveSeats(
            @RequestBody BusReservationRequest request,
            Authentication authentication) {

        try {
            if (!isAuthenticated(authentication)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false,
                                "message", "Please sign in."));
            }

            if (request == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false,
                                "message", "Reservation request is required."));
            }

            BusReservationResponse response =
                    reservationService.reserveSeats(
                            request,
                            authentication.getName()
                    );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(response);

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false,
                            "message", exception.getMessage()));

        } catch (IllegalStateException exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("success", false,
                            "message", exception.getMessage()));

        } catch (Exception exception) {
            log.error("Bus reservation failed", exception);

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false,
                            "message", "Unable to create reservation."));
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyBookings(Authentication authentication) {
        if (!isAuthenticated(authentication)) {
            return error(HttpStatus.UNAUTHORIZED,
                    "Please sign in to view your bus bookings.");
        }
        return ResponseEntity.ok(
                bookingRepository.findByCustomerEmailOrderByCreatedAtDesc(
                        authentication.getName().trim()));
    }

    /*
     * DEVELOPMENT ONLY.
     * This confirms a demo booking, not a real payment.
     */
    @PostMapping("/{bookingId}/demo-payment-confirmation")
    public ResponseEntity<Map<String, Object>> confirmDemoPayment(
            @PathVariable String bookingId,
            Authentication authentication) {

        try {
            if (!isAuthenticated(authentication)) {
                return error(HttpStatus.UNAUTHORIZED,
                        "Please sign in before confirming the booking.");
            }

            BusBooking booking = bookingRepository.findById(bookingId)
                    .orElse(null);

            if (booking == null) {
                return error(HttpStatus.NOT_FOUND,
                        "Booking was not found.");
            }

            String authenticatedEmail =
                    authentication.getName().trim();

            String bookingEmail =
                    booking.getCustomerEmail() == null
                            ? ""
                            : booking.getCustomerEmail().trim();

            if (!authenticatedEmail.equalsIgnoreCase(bookingEmail)) {
                return error(HttpStatus.FORBIDDEN,
                        "You are not authorized to confirm this booking.");
            }

            /*
             * Use the fare stored by Order Service.
             * Never accept the amount from the browser.
             */
            BusBooking confirmed =
                    confirmationService.confirmBooking(
                            booking.getBookingReference(),
                            booking.getTotalFarePaise()
                    );

            Map<String, Object> result = new LinkedHashMap<>();

            result.put("success", true);
            result.put("bookingReference",
                    confirmed.getBookingReference());
            result.put("bookingStatus",
                    confirmed.getBookingStatus());
            result.put("paymentStatus",
                    confirmed.getPaymentStatus());
            result.put("supplierStatus",
                    confirmed.getSupplierStatus());
            result.put("message",
                    "Demo confirmation successful. No real payment was collected. The bus operator has not confirmed the ticket.");

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException exception) {
            return error(HttpStatus.BAD_REQUEST, exception.getMessage());

        } catch (IllegalStateException exception) {
            return error(HttpStatus.CONFLICT, exception.getMessage());

        } catch (Exception exception) {
            log.error("Demo bus payment confirmation failed", exception);

            return error(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to confirm demo booking. Please try again.");
        }
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private ResponseEntity<Map<String, Object>> error(
            HttpStatus status,
            String message) {

        return ResponseEntity.status(status)
                .body(Map.of(
                        "success", false,
                        "message", message
                ));
    }
}
