package in.stonedelivery.product;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/{productId}/reviews")
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;

    public ReviewController(
            ReviewRepository reviewRepository,
            ProductRepository productRepository) {

        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public ResponseEntity<List<Review>> getReviews(
            @PathVariable String productId) {

        if (!productRepository.existsById(productId)) {
            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND);
        }

        List<Review> reviews =
                reviewRepository
                        .findByProductIdOrderByCreatedAtDesc(
                                productId);

        return new ResponseEntity<>(
                reviews,
                HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<Review> addReview(
            @PathVariable String productId,
            @RequestBody ReviewRequest request) {

        if (!productRepository.existsById(productId)) {
            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND);
        }

        if (request == null
                || request.getUserId() == null
                || request.getUserId()
                        .trim().isEmpty()
                || request.getRating() < 1
                || request.getRating() > 5) {

            return new ResponseEntity<>(
                    HttpStatus.BAD_REQUEST);
        }

        Review review = new Review();

        review.setProductId(productId);
        review.setUserId(
                request.getUserId().trim());
        review.setUserName(
                request.getUserName());
        review.setRating(
                request.getRating());
        review.setComment(
                request.getComment());
        review.setCreatedAt(
                Instant.now());

        Review savedReview =
                reviewRepository.save(review);

        return new ResponseEntity<>(
                savedReview,
                HttpStatus.CREATED);
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable String productId,
            @PathVariable String reviewId) {

        Review review =
                reviewRepository.findById(reviewId)
                        .orElse(null);

        if (review == null
                || !productId.equals(
                        review.getProductId())) {

            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND);
        }

        reviewRepository.delete(review);

        return new ResponseEntity<>(
                HttpStatus.NO_CONTENT);
    }

    public static class ReviewRequest {

        private String userId;
        private String userName;
        private int rating;
        private String comment;

        public ReviewRequest() {
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getUserName() {
            return userName;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }

        public int getRating() {
            return rating;
        }

        public void setRating(int rating) {
            this.rating = rating;
        }

        public String getComment() {
            return comment;
        }

        public void setComment(String comment) {
            this.comment = comment;
        }
    }
}