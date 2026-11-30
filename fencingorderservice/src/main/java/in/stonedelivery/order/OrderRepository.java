
package in.stonedelivery.order;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface OrderRepository
        extends MongoRepository<OrderRecord, String> {

    List<OrderRecord> findByCustomerEmailOrderByCreatedAtDesc(
            String customerEmail);
}
