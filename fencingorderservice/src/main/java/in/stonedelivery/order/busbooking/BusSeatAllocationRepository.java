
package in.stonedelivery.order.busbooking;

import java.time.Instant;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusSeatAllocationRepository
        extends MongoRepository<BusSeatAllocation, String> {

    // Find all allocations for a trip.
    List<BusSeatAllocation> findByTripId(String tripId);

    // Find allocations by trip and status.
    List<BusSeatAllocation> findByTripIdAndStatus(
            String tripId,
            String status
    );

    /*
     * Delete ONLY expired HELD allocations.
     * BOOKED seats must never be deleted by hold cleanup.
     */
    void deleteByTripIdAndSeatNumberAndStatusAndExpiresAtLessThanEqual(
            String tripId,
            String seatNumber,
            String status,
            Instant expiry
    );

    // Delete allocations belonging to a booking.
    void deleteByBookingId(String bookingId);
}
