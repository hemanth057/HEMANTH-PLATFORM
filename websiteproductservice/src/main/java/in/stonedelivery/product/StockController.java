
package in.stonedelivery.product;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sellers/{sellerId}/products/{productId}/stock")
public class StockController {

    private final SellerRepository sellerRepository;
    private final ProductRepository productRepository;

    public StockController(
            SellerRepository sellerRepository,
            ProductRepository productRepository) {

        this.sellerRepository = sellerRepository;
        this.productRepository = productRepository;
    }

    // GET CURRENT STOCK

    @GetMapping
    public ResponseEntity<Integer> getStock(
            @PathVariable String sellerId,
            @PathVariable String productId) {

        if (!sellerRepository.existsById(sellerId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Product product = productRepository.findById(productId)
                .orElse(null);

        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        if (!sellerId.equals(product.getSellerId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(product.getStock());
    }

    // UPDATE STOCK

    @PutMapping
    public ResponseEntity<Product> updateStock(
            @PathVariable String sellerId,
            @PathVariable String productId,
            @RequestBody StockRequest request) {

        if (!sellerRepository.existsById(sellerId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        if (request == null || request.getStock() < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        Product product = productRepository.findById(productId)
                .orElse(null);

        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        if (!sellerId.equals(product.getSellerId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        product.setStock(request.getStock());
        product.setUpdatedAt(LocalDateTime.now());

        Product updatedProduct = productRepository.save(product);

        return ResponseEntity.ok(updatedProduct);
    }

    // STOCK REQUEST

    public static class StockRequest {

        private int stock;

        public StockRequest() {
        }

        public int getStock() {
            return stock;
        }

        public void setStock(int stock) {
            this.stock = stock;
        }
    }
}
