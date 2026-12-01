package in.stonedelivery.product;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AgricultureBookingRepository extends MongoRepository<AgricultureBooking, String> {
    List<AgricultureBooking> findAllByOrderByCreatedAtDesc();
}