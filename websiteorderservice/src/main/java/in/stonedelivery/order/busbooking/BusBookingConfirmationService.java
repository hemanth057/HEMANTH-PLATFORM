
package in.stonedelivery.order.busbooking;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BusBookingConfirmationService {

    private final BusBookingRepository bookingRepository;
    private final BusSeatAllocationRepository seatAllocationRepository;

    public BusBookingConfirmationService(
            BusBookingRepository bookingRepository,
            BusSeatAllocationRepository seatAllocationRepository) {

        this.bookingRepository = bookingRepository;
        this.seatAllocationRepository = seatAllocationRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public BusBooking confirmBooking(
            String bookingReference,
            long amountPaise) {

        if (bookingReference == null || bookingReference.isBlank()) {
            throw new IllegalArgumentException(
                    "Booking reference is required."
            );
        }

        if (amountPaise <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero."
            );
        }

        BusBooking booking = bookingRepository
                .findByBookingReference(bookingReference.trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Bus booking was not found."
                ));

        /*
         * Idempotency:
         * A repeated confirmation with the same amount
         * must not book the seats again.
         */
        if ("PAID".equalsIgnoreCase(booking.getPaymentStatus())
                && "CONFIRMED".equalsIgnoreCase(
                        booking.getBookingStatus())) {

            if (booking.getTotalFarePaise() != amountPaise) {
                throw new IllegalArgumentException(
                        "Payment amount does not match the booking fare."
                );
            }

            return booking;
        }

        if (!"PENDING_PAYMENT".equalsIgnoreCase(
                booking.getBookingStatus())) {

            throw new IllegalStateException(
                    "This booking is not waiting for payment."
            );
        }

        if (!"PENDING".equalsIgnoreCase(
                booking.getPaymentStatus())) {

            throw new IllegalStateException(
                    "This booking cannot accept another payment confirmation."
            );
        }

        /*
         * Verify the amount against the saved booking.
         * Never trust the amount supplied by the browser.
         */
        if (booking.getTotalFarePaise() != amountPaise) {
            throw new IllegalArgumentException(
                    "Payment amount does not match the booking fare."
            );
        }

        /*
         * Check reservation expiry.
         */
        Instant now = Instant.now();

        if (booking.getReservationExpiresAt() == null
                || !booking.getReservationExpiresAt().isAfter(now)) {

            throw new IllegalStateException(
                    "Seat reservation has expired. Please search and book again."
            );
        }

        if (booking.getSeatNumbers() == null
                || booking.getSeatNumbers().isEmpty()) {

            throw new IllegalStateException(
                    "No seats are associated with this booking."
            );
        }

        /*
         * Find held allocations for this trip.
         */
        List<BusSeatAllocation> heldAllocations =
                seatAllocationRepository.findByTripIdAndStatus(
                        booking.getTripId(),
                        "HELD"
                );

        /*
         * Keep only allocations belonging to this booking.
         */
        List<BusSeatAllocation> bookingAllocations =
                heldAllocations.stream()
                        .filter(allocation ->
                                Objects.equals(
                                        allocation.getBookingId(),
                                        booking.getId()
                                ))
                        .toList();

        /*
         * Compare allocated seats with booking seats.
         */
        List<String> expectedSeats =
                new ArrayList<>(booking.getSeatNumbers());

        List<String> allocatedSeats =
                bookingAllocations.stream()
                        .map(BusSeatAllocation::getSeatNumber)
                        .sorted(Comparator.naturalOrder())
                        .toList();

        expectedSeats.sort(Comparator.naturalOrder());

        if (!expectedSeats.equals(allocatedSeats)) {
            throw new IllegalStateException(
                    "One or more reserved seats are no longer available."
            );
        }

        /*
         * Check each allocation's expiry and confirm seats.
         */
        for (BusSeatAllocation allocation : bookingAllocations) {

            if (allocation.getExpiresAt() == null
                    || !allocation.getExpiresAt().isAfter(now)) {

                throw new IllegalStateException(
                        "One or more seat reservations have expired."
                );
            }

            allocation.setStatus("BOOKED");

            seatAllocationRepository.save(allocation);
        }

        /*
         * Update booking payment and booking status.
         */
        booking.setPaymentStatus("PAID");
        booking.setBookingStatus("CONFIRMED");
        booking.setUpdatedAt(now);

        /*
         * This confirms the local booking only.
         * It does not mean the bus operator has issued a ticket.
         */
        booking.setSupplierStatus("NOT_CONFIRMED");

        return bookingRepository.save(booking);
    }
}
