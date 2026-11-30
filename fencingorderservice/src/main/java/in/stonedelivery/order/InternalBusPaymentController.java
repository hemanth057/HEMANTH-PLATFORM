
package in.stonedelivery.order;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.stonedelivery.order.busbooking.BusBooking;
import in.stonedelivery.order.busbooking.BusBookingRepository;
import in.stonedelivery.order.busbooking.BusSeatAllocation;
import in.stonedelivery.order.busbooking.BusSeatAllocationRepository;

@RestController
@RequestMapping("/api/internal/bus-bookings")
public class InternalBusPaymentController {

    private final BusBookingRepository bookingRepository;
    private final BusSeatAllocationRepository seatAllocationRepository;

    @Value("${app.internal.service-key}")
    private String internalServiceKey;

    public InternalBusPaymentController(
            BusBookingRepository bookingRepository,
            BusSeatAllocationRepository seatAllocationRepository) {

        this.bookingRepository = bookingRepository;
        this.seatAllocationRepository = seatAllocationRepository;
    }

    // ============================================================
    // GET BUS BOOKING PAYMENT DETAILS
    // ============================================================

    @GetMapping("/{bookingId}/payment-details")
    public ResponseEntity<Map<String, Object>> getPaymentDetails(
            @PathVariable String bookingId,
            @RequestHeader(
                    name = "X-Internal-Service-Key",
                    required = false
            ) String suppliedKey) {

        if (!isValidInternalKey(suppliedKey)) {
            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Unauthorized internal service request."
            );
        }

        BusBooking booking = bookingRepository
                .findById(bookingId)
                .orElse(null);

        if (booking == null) {
            return error(
                    HttpStatus.NOT_FOUND,
                    "Bus booking was not found."
            );
        }

        if (booking.getCustomerEmail() == null
                || booking.getCustomerEmail().isBlank()
                || booking.getTotalFarePaise() <= 0
                || booking.getCurrency() == null
                || !"INR".equalsIgnoreCase(booking.getCurrency())) {

            return error(
                    HttpStatus.CONFLICT,
                    "Bus booking payment details are incomplete."
            );
        }

        if (!"PENDING_PAYMENT".equalsIgnoreCase(
                booking.getBookingStatus())) {

            return error(
                    HttpStatus.CONFLICT,
                    "This bus booking is not waiting for payment."
            );
        }

        Instant now = Instant.now();

        if (booking.getReservationExpiresAt() == null
                || !booking.getReservationExpiresAt().isAfter(now)) {

            return error(
                    HttpStatus.CONFLICT,
                    "The bus seat reservation has expired."
            );
        }

        Map<String, Object> result = new HashMap<>();

        result.put("success", true);
        result.put("bookingId", booking.getId());
        result.put("bookingReference", booking.getBookingReference());
        result.put("customerEmail", booking.getCustomerEmail());
        result.put("customerName", booking.getCustomerName());
        result.put("phone", booking.getPhone());
        result.put("tripId", booking.getTripId());
        result.put("operatorName", booking.getOperatorName());
        result.put("from", booking.getSource());
        result.put("to", booking.getDestination());
        result.put("journeyDate", booking.getJourneyDate());
        result.put("seatNumbers", booking.getSeatNumbers());
        result.put("amountPaise", booking.getTotalFarePaise());
        result.put("currency", booking.getCurrency());
        result.put("bookingStatus", booking.getBookingStatus());
        result.put("paymentStatus", booking.getPaymentStatus());
        result.put("supplierStatus", booking.getSupplierStatus());
        result.put("inventoryMode", booking.getInventoryMode());
        result.put("reservationExpiresAt",
                booking.getReservationExpiresAt());

        return ResponseEntity.ok(result);
    }

    // ============================================================
    // SAVE RAZORPAY ORDER ID
    // ============================================================

    @PostMapping("/{bookingId}/razorpay-order")
    public ResponseEntity<Map<String, Object>> saveRazorpayOrder(
            @PathVariable String bookingId,
            @RequestHeader(
                    name = "X-Internal-Service-Key",
                    required = false
            ) String suppliedKey,
            @RequestBody Map<String, String> request) {

        if (!isValidInternalKey(suppliedKey)) {
            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Unauthorized internal service request."
            );
        }

        BusBooking booking = bookingRepository
                .findById(bookingId)
                .orElse(null);

        if (booking == null) {
            return error(
                    HttpStatus.NOT_FOUND,
                    "Bus booking not found."
            );
        }

        if (!"PENDING_PAYMENT".equalsIgnoreCase(
                booking.getBookingStatus())
                || !"PENDING".equalsIgnoreCase(
                        booking.getPaymentStatus())) {

            return error(
                    HttpStatus.CONFLICT,
                    "Booking is not waiting for payment."
            );
        }

        Instant now = Instant.now();

        if (booking.getReservationExpiresAt() == null
                || !booking.getReservationExpiresAt().isAfter(now)) {

            return error(
                    HttpStatus.CONFLICT,
                    "Seat reservation has expired."
            );
        }

        String razorpayOrderId = request == null
                ? null
                : request.get("razorpayOrderId");

        if (razorpayOrderId == null || razorpayOrderId.isBlank()) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    "Razorpay order ID is required."
            );
        }

        booking.setRazorpayOrderId(razorpayOrderId.trim());
        booking.setUpdatedAt(now);

        bookingRepository.save(booking);

        Map<String, Object> result = new HashMap<>();

        result.put("success", true);
        result.put("bookingId", booking.getId());
        result.put("razorpayOrderId", booking.getRazorpayOrderId());

        return ResponseEntity.ok(result);
    }

    // ============================================================
    // CONFIRM BUS MOCK PAYMENT
    // ============================================================

    @PostMapping("/{bookingId}/mock-payment-confirmation")
    public ResponseEntity<Map<String, Object>> confirmMockPayment(
            @PathVariable String bookingId,
            @RequestHeader(
                    name = "X-Internal-Service-Key",
                    required = false
            ) String suppliedKey) {

        if (!isValidInternalKey(suppliedKey)) {
            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Unauthorized internal service request."
            );
        }

        BusBooking booking = bookingRepository
                .findById(bookingId)
                .orElse(null);

        if (booking == null) {
            return error(
                    HttpStatus.NOT_FOUND,
                    "Bus booking not found."
            );
        }

        // Make repeated confirmation requests idempotent.
        if ("DEMO_CONFIRMED".equalsIgnoreCase(
                booking.getBookingStatus())) {

            Map<String, Object> result = new HashMap<>();

            result.put("success", true);
            result.put("bookingReference",
                    booking.getBookingReference());
            result.put("bookingStatus", "DEMO_CONFIRMED");
            result.put("paymentStatus", "MOCK_CONFIRMED");
            result.put("supplierStatus",
                    booking.getSupplierStatus());
            result.put("message",
                    "This demo booking has already been confirmed.");

            return ResponseEntity.ok(result);
        }

        if (!"PENDING_PAYMENT".equalsIgnoreCase(
                booking.getBookingStatus())) {

            return error(
                    HttpStatus.CONFLICT,
                    "This booking is not waiting for payment."
            );
        }

        Instant now = Instant.now();

        if (booking.getReservationExpiresAt() == null
                || !booking.getReservationExpiresAt().isAfter(now)) {

            return error(
                    HttpStatus.CONFLICT,
                    "The seat reservation has expired. Please search and reserve again."
            );
        }

        if (booking.getSeatNumbers() == null
                || booking.getSeatNumbers().isEmpty()) {

            return error(
                    HttpStatus.CONFLICT,
                    "This booking does not contain reserved seats."
            );
        }

        List<BusSeatAllocation> heldAllocations =
                seatAllocationRepository.findByTripIdAndStatus(
                        booking.getTripId(),
                        "HELD"
                );

        List<BusSeatAllocation> bookingAllocations =
                heldAllocations.stream()
                        .filter(allocation ->
                                booking.getId().equals(
                                        allocation.getBookingId()))
                        .filter(allocation ->
                                allocation.getExpiresAt() != null
                                        && allocation.getExpiresAt()
                                                .isAfter(now))
                        .toList();

        if (bookingAllocations.size()
                != booking.getSeatNumbers().size()) {

            return error(
                    HttpStatus.CONFLICT,
                    "One or more reserved seats are no longer available. Payment confirmation was not completed."
            );
        }

        // DEMO ONLY: This does not verify a real payment.
        booking.setPaymentStatus("MOCK_CONFIRMED");

        // This is not a real supplier ticket.
        booking.setBookingStatus("DEMO_CONFIRMED");

        booking.setSupplierStatus("NOT_CONFIRMED");
        booking.setUpdatedAt(now);

        // Convert held seats into booked demo seats.
        for (BusSeatAllocation allocation : bookingAllocations) {

            allocation.setStatus("BOOKED");
            allocation.setExpiresAt(null);

            seatAllocationRepository.save(allocation);
        }

        bookingRepository.save(booking);

        Map<String, Object> result = new HashMap<>();

        result.put("success", true);
        result.put("bookingReference",
                booking.getBookingReference());

        result.put("bookingStatus", "DEMO_CONFIRMED");
        result.put("paymentStatus", "MOCK_CONFIRMED");
        result.put("supplierStatus", "NOT_CONFIRMED");
        result.put("totalFarePaise",
                booking.getTotalFarePaise());
        result.put("currency", booking.getCurrency());
        result.put("seats", booking.getSeatNumbers());

        result.put("message",
                "Mock payment successful. Your demo bus booking is confirmed. Real supplier confirmation is pending.");

        return ResponseEntity.ok(result);
    }

    // ============================================================
    // INTERNAL SERVICE AUTHENTICATION
    // ============================================================

    private boolean isValidInternalKey(String suppliedKey) {

        if (suppliedKey == null
                || suppliedKey.isBlank()
                || internalServiceKey == null
                || internalServiceKey.isBlank()) {

            return false;
        }

        return MessageDigest.isEqual(
                internalServiceKey.getBytes(StandardCharsets.UTF_8),
                suppliedKey.getBytes(StandardCharsets.UTF_8)
        );
    }

    // ============================================================
    // COMMON ERROR RESPONSE
    // ============================================================

    private ResponseEntity<Map<String, Object>> error(
            HttpStatus status,
            String message) {

        Map<String, Object> result = new HashMap<>();

        result.put("success", false);
        result.put("message", message);

        return ResponseEntity
                .status(status)
                .body(result);
    }
}
