package in.stonedelivery.product;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface MovieSeatReservationRepository
        extends MongoRepository<MovieSeatReservation, String> {

    Optional<MovieSeatReservation> findByShowIdAndSeatNumber(
            String showId,
            String seatNumber);

    List<MovieSeatReservation> findByShowId(String showId);

    List<MovieSeatReservation> findByBookingId(String bookingId);

    void deleteByBookingId(String bookingId);

    List<MovieSeatReservation> findByShowIdAndStatus(
            String showId,
            String status);

    List<MovieSeatReservation> findByBookingIdAndStatus(
            String bookingId,
            String status);
}