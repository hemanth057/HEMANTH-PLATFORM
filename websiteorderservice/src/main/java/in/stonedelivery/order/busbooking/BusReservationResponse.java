package in.stonedelivery.order.busbooking;

import java.time.Instant;
import java.util.List;

public record BusReservationResponse(
        boolean success,
        String bookingId,
        String bookingReference,
        String tripId,
        List<String> seatNumbers,
        String bookingStatus,
        String message,
        Instant reservationExpiresAt,
        long totalFarePaise,
        String currency
) {
}