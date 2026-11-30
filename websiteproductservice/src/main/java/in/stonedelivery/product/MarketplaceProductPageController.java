package in.stonedelivery.product;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/marketplace/products")
public class MarketplaceProductPageController {

    private final ProductRepository productRepository;

    public MarketplaceProductPageController(
            ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<?> getProduct(
            @PathVariable String productId) {

        if (productId == null || productId.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Product ID is required.");
        }

        Optional<Product> optionalProduct =
                productRepository.findById(productId);

        if (optionalProduct.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Product not found.");
        }

        Product product = optionalProduct.get();

        if (!product.isActive()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Product is not available.");
        }

        return ResponseEntity.ok(product);
    }
}