package in.stonedelivery.product;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ReviewRepository
        extends MongoRepository<Review, String> {

    List<Review> findByProductIdOrderByCreatedAtDesc(
            String productId);

    List<Review> findByUserId(String userId);
}