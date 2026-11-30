package in.stonedelivery.product;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/wishlist")
public class CustomerWishlistController {

    private final CustomerWishlistRepository wishlistRepository;

    private final ProductRepository productRepository;

    public CustomerWishlistController(
            CustomerWishlistRepository wishlistRepository,
            ProductRepository productRepository) {

        this.wishlistRepository = wishlistRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public ResponseEntity<?> getMyWishlist(
            Authentication authentication) {

        String email = getEmail(authentication);

        if (email == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("User is not logged in.");
        }

        List<CustomerWishlist> wishlist =
                wishlistRepository
                        .findByCustomerEmailAndActiveTrue(email);

        return ResponseEntity.ok(wishlist);
    }

    @PostMapping("/{productId}")
    public ResponseEntity<?> addToWishlist(
            Authentication authentication,
            @PathVariable String productId) {

        String email = getEmail(authentication);

        if (email == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("User is not logged in.");
        }

        if (productId == null
                || productId.trim().isEmpty()) {

            return ResponseEntity
                    .badRequest()
                    .body("Product ID is required.");
        }

        productId = productId.trim();

        if (!productRepository.existsById(productId)) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Product not found.");
        }

        CustomerWishlist existing =
                wishlistRepository
                        .findByCustomerEmailAndProductIdAndActiveTrue(
                                email,
                                productId)
                        .orElse(null);

        if (existing != null) {

            return ResponseEntity.ok(existing);
        }

        CustomerWishlist wishlist =
                new CustomerWishlist(
                        email,
                        productId);

        CustomerWishlist saved =
                wishlistRepository.save(wishlist);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(saved);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<?> removeFromWishlist(
            Authentication authentication,
            @PathVariable String productId) {

        String email = getEmail(authentication);

        if (email == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("User is not logged in.");
        }

        CustomerWishlist wishlist =
                wishlistRepository
                        .findByCustomerEmailAndProductIdAndActiveTrue(
                                email,
                                productId)
                        .orElse(null);

        if (wishlist == null) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Product is not in your wishlist.");
        }

        wishlist.setActive(false);

        wishlist.setUpdatedAt(
                LocalDateTime.now());

        wishlistRepository.save(wishlist);

        return ResponseEntity.ok(
                "Product removed from wishlist.");
    }

    private String getEmail(
            Authentication authentication) {

        if (authentication == null
                || authentication.getName() == null
                || authentication.getName()
                        .trim()
                        .isEmpty()) {

            return null;
        }

        return authentication.getName()
                .trim()
                .toLowerCase();
    }
}