package in.stonedelivery.product;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface DeliveryNotificationRepository
        extends MongoRepository<DeliveryNotification, String> {

    List<DeliveryNotification> findByCustomerIdOrderByCreatedAtDesc(
            String customerId);

    List<DeliveryNotification> findByCustomerIdAndReadFalseOrderByCreatedAtDesc(
            String customerId);

    List<DeliveryNotification> findByCustomerIdAndOrderIdOrderByCreatedAtDesc(
            String customerId,
            String orderId);
}