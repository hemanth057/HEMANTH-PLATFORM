package in.stonedelivery.product;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface MarketplaceDeliveryOrderRepository
        extends MongoRepository<MarketplaceDeliveryOrder, String> {

    Optional<MarketplaceDeliveryOrder> findByOrderId(String orderId);

    List<MarketplaceDeliveryOrder> findByCustomerIdOrderByCreatedAtDesc(
            String customerId);

    List<MarketplaceDeliveryOrder> findByStatusOrderByCreatedAtAsc(
            String status);

    List<MarketplaceDeliveryOrder> findByStatusInOrderByCreatedAtAsc(
            List<String> statuses);

    List<MarketplaceDeliveryOrder> findByDeliveryPartnerIdOrderByCreatedAtDesc(
            String deliveryPartnerId);
}