package in.stonedelivery.product;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/{productId}/rating")
public class ProductRatingController {

    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;

    public ProductRatingController(
            ProductRepository productRepository,
            ReviewRepository reviewRepository) {

        this.productRepository = productRepository;
        this.reviewRepository = reviewRepository;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getRating(
            @PathVariable String productId) {

        if (!productRepository.existsById(productId)) {
            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND);
        }

        List<Review> reviews =
                reviewRepository
                        .findByProductIdOrderByCreatedAtDesc(
                                productId);

        double averageRating = 0.0;

        if (!reviews.isEmpty()) {

            int totalRating = 0;

            for (Review review : reviews) {
                totalRating += review.getRating();
            }

            averageRating =
                    (double) totalRating / reviews.size();
        }

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("productId", productId);
        response.put("averageRating", averageRating);
        response.put("reviewCount", reviews.size());

        return new ResponseEntity<>(
                response,
                HttpStatus.OK);
    }
}