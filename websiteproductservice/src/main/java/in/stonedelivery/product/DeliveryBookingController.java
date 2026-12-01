package in.stonedelivery.product;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/delivery/bookings")
public class DeliveryBookingController {

    private final DeliveryBookingRepository bookingRepository;

    public DeliveryBookingController(
            DeliveryBookingRepository bookingRepository) {

        this.bookingRepository = bookingRepository;
    }

    @PostMapping
    public ResponseEntity<DeliveryBooking> createBooking(
            @RequestBody DeliveryBooking booking,
            Authentication authentication) {

        if (!isAuthenticatedCustomer(authentication)) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        if (booking == null
                || booking.getOrderId() == null
                || booking.getOrderId().trim().isEmpty()
                || booking.getPickupAddress() == null
                || booking.getDeliveryAddress() == null
                || booking.getDistanceKm() < 0
                || booking.getDeliveryChargePaise() < 0) {

            return new ResponseEntity<>(
                    HttpStatus.BAD_REQUEST);
        }

        if (bookingRepository
                .findByOrderId(
                        booking.getOrderId().trim())
                .isPresent()) {

            return new ResponseEntity<>(
                    HttpStatus.CONFLICT);
        }

        booking.setId(null);
        booking.setOrderId(
                booking.getOrderId().trim());
        booking.setCustomerId(
                authentication.getName().trim().toLowerCase());

        booking.setStatus("REQUESTED");

        booking.setCreatedAt(
                Instant.now());

        booking.setUpdatedAt(
                Instant.now());

        DeliveryBooking savedBooking =
                bookingRepository.save(booking);

        return new ResponseEntity<>(
                savedBooking,
                HttpStatus.CREATED);
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<DeliveryBooking> getBooking(
            @PathVariable String bookingId) {

        DeliveryBooking booking =
                bookingRepository.findById(bookingId)
                        .orElse(null);

        if (booking == null) {
            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(
                booking,
                HttpStatus.OK);
    }

    @GetMapping("/customer/my")
    public ResponseEntity<?> getMyCustomerBookings(Authentication authentication) {
        if (!isAuthenticatedCustomer(authentication)) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        return ResponseEntity.ok(bookingRepository.findByCustomerId(
                authentication.getName().trim().toLowerCase()));
    }

    private boolean isAuthenticatedCustomer(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
                && authentication.getName() != null
                && !authentication.getName().trim().isEmpty();
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<DeliveryBooking>> getBookingsByStatus(
            @PathVariable String status) {

        List<DeliveryBooking> bookings =
                bookingRepository
                        .findByStatus(status);

        return new ResponseEntity<>(
                bookings,
                HttpStatus.OK);
    }

    @PutMapping("/{bookingId}/status")
    public ResponseEntity<DeliveryBooking> updateStatus(
            @PathVariable String bookingId,
            @RequestBody StatusRequest request) {

        if (request == null
                || request.getStatus() == null
                || request.getStatus()
                        .trim().isEmpty()) {

            return new ResponseEntity<>(
                    HttpStatus.BAD_REQUEST);
        }

        DeliveryBooking booking =
                bookingRepository.findById(bookingId)
                        .orElse(null);

        if (booking == null) {
            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND);
        }

        booking.setStatus(
                request.getStatus()
                        .trim()
                        .toUpperCase());

        booking.setUpdatedAt(
                Instant.now());

        DeliveryBooking updatedBooking =
                bookingRepository.save(booking);

        return new ResponseEntity<>(
                updatedBooking,
                HttpStatus.OK);
    }

    @DeleteMapping("/{bookingId}")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable String bookingId) {

        DeliveryBooking booking =
                bookingRepository.findById(bookingId)
                        .orElse(null);

        if (booking == null) {
            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND);
        }

        booking.setStatus("CANCELLED");
        booking.setUpdatedAt(
                Instant.now());

        bookingRepository.save(booking);

        return new ResponseEntity<>(
                HttpStatus.NO_CONTENT);
    }

    public static class StatusRequest {

        private String status;

        public StatusRequest() {
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}