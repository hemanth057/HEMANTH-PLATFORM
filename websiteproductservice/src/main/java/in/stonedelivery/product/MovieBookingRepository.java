
package in.stonedelivery.product;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface MovieBookingRepository
        extends MongoRepository<MovieBooking, String> {

    List<MovieBooking> findByCustomerEmailOrderByBookingTimeDesc(
            String customerEmail
    );

    Optional<MovieBooking> findByBookingNumber(
            String bookingNumber
    );

    List<MovieBooking> findByShowId(String showId);
}
