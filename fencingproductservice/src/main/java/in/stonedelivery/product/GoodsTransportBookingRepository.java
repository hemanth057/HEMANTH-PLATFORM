package in.stonedelivery.product;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface GoodsTransportBookingRepository
        extends MongoRepository<GoodsTransportBooking, String> {

    List<GoodsTransportBooking>
    findByCustomerIdOrderByCreatedAtDesc(String customerId);

    List<GoodsTransportBooking>
    findByStatusOrderByCreatedAtAsc(String status);

    List<GoodsTransportBooking>
    findByDriverIdOrderByCreatedAtDesc(String driverId);

    List<GoodsTransportBooking>
    findByStatusAndPickupLocationOrderByCreatedAtAsc(
            String status,
            String pickupLocation);
}