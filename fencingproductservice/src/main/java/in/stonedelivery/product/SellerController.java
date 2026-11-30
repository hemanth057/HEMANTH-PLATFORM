
package in.stonedelivery.product;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sellers")
public class SellerController {

    private final SellerRepository sellerRepository;
    private final ProductRepository productRepository;

    public SellerController(
            SellerRepository sellerRepository,
            ProductRepository productRepository) {

        this.sellerRepository = sellerRepository;
        this.productRepository = productRepository;
    }

    // SELLER LIST - PUBLIC
    @GetMapping
    public List<Seller> getAllSellers() {
        return sellerRepository.findAll();
    }

    // SELLER BY ID - PUBLIC
    @GetMapping("/{sellerId}")
    public ResponseEntity<Seller> getSeller(
            @PathVariable String sellerId) {

        return sellerRepository.findById(sellerId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // PRODUCTS OF A SELLER - PUBLIC
    @GetMapping("/{sellerId}/products")
    public ResponseEntity<List<Product>> getSellerProducts(
            @PathVariable String sellerId) {

        List<Product> products =
                productRepository.findBySellerIdAndActiveTrue(sellerId);

        return ResponseEntity.ok(products);
    }

    // CREATE SELLER - ADMIN ONLY
    @PostMapping
    public ResponseEntity<?> createSeller(
            Authentication authentication,
            @RequestBody Seller seller) {

        if (!isAdmin(authentication)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Only an administrator can create seller accounts.");
        }

        if (seller == null
                || seller.getEmail() == null
                || seller.getEmail().trim().isEmpty()) {

            return ResponseEntity
                    .badRequest()
                    .body("Seller email is required.");
        }

        String email = seller.getEmail()
                .trim()
                .toLowerCase();

        if (sellerRepository.findByEmail(email) != null) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("A seller account already exists for this email.");
        }

        seller.setEmail(email);

        Seller savedSeller = sellerRepository.save(seller);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedSeller);
    }

    // UPDATE SELLER - OWNER OR ADMIN ONLY
    @PutMapping("/{sellerId}")
    public ResponseEntity<?> updateSeller(
            @PathVariable String sellerId,
            @RequestBody Seller request,
            Authentication authentication) {

        if (!isAuthenticated(authentication)) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Login is required.");
        }

        Seller existingSeller =
                sellerRepository.findById(sellerId).orElse(null);

        if (existingSeller == null) {
            return ResponseEntity.notFound().build();
        }

        boolean isOwner =
                existingSeller.getEmail() != null
                && existingSeller.getEmail()
                        .trim()
                        .equalsIgnoreCase(authentication.getName());

        if (!isOwner && !isAdmin(authentication)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("You cannot update another seller's account.");
        }

        if (request == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Request body is required.");
        }

        // Update editable seller profile fields.
        existingSeller.setName(request.getName());
        existingSeller.setMobile(request.getMobile());
        existingSeller.setAddress(request.getAddress());

        Seller updatedSeller =
                sellerRepository.save(existingSeller);

        return ResponseEntity.ok(updatedSeller);
    }

    // DELETE SELLER - ADMIN ONLY
    @DeleteMapping("/{sellerId}")
    public ResponseEntity<?> deleteSeller(
            @PathVariable String sellerId,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Only an administrator can delete seller accounts.");
        }

        if (!sellerRepository.existsById(sellerId)) {
            return ResponseEntity.notFound().build();
        }

        sellerRepository.deleteById(sellerId);

        return ResponseEntity.noContent().build();
    }

    // AUTHENTICATION HELPERS
    private boolean isAuthenticated(
            Authentication authentication) {

        return authentication != null
                && authentication.isAuthenticated()
                && authentication.getName() != null
                && !authentication.getName().trim().isEmpty();
    }

    private boolean isAdmin(
            Authentication authentication) {

        if (!isAuthenticated(authentication)) {
            return false;
        }

        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ADMIN"));
    }
}