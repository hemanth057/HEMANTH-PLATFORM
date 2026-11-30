package in.stonedelivery.order;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface MarketplaceOrderRepository
        extends MongoRepository<MarketplaceOrder, String> {

    List<MarketplaceOrder>
    findByCustomerEmailOrderByCreatedAtDesc(String customerEmail);
}