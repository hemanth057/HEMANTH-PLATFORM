package in.stonedelivery.product;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface CustomerWishlistRepository
        extends MongoRepository<CustomerWishlist, String> {

    List<CustomerWishlist>
    findByCustomerEmailAndActiveTrue(
            String customerEmail);

    Optional<CustomerWishlist>
    findByCustomerEmailAndProductIdAndActiveTrue(
            String customerEmail,
            String productId);
}