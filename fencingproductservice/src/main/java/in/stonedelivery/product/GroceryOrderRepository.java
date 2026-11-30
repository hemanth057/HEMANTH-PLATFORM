
package in.stonedelivery.product;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface GroceryOrderRepository
        extends MongoRepository<GroceryOrder, String> {

    Optional<GroceryOrder>
    findByCustomerEmailAndCheckoutRequestId(
            String customerEmail,
            String checkoutRequestId
    );

    List<GroceryOrder>
    findByCustomerEmailOrderByCreatedAtDesc(
            String customerEmail
    );

    Optional<GroceryOrder>
    findByOrderNumberAndCustomerEmail(
            String orderNumber,
            String customerEmail
    );
}
