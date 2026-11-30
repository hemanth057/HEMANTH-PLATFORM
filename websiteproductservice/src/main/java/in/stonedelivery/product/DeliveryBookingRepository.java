package in.stonedelivery.product;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface DeliveryBookingRepository
        extends MongoRepository<DeliveryBooking, String> {

    Optional<DeliveryBooking> findByOrderId(String orderId);

    List<DeliveryBooking> findByCustomerId(String customerId);

    List<DeliveryBooking> findByStatus(String status);
}