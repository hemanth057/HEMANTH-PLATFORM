
package in.stonedelivery.order.busbooking;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusBookingRepository
        extends MongoRepository<BusBooking, String> {

    Optional<BusBooking> findByBookingReference(
            String bookingReference
    );

    List<BusBooking> findByCustomerEmailOrderByCreatedAtDesc(
            String customerEmail
    );
}
