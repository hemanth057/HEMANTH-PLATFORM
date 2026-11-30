
package in.stonedelivery.product;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sellers")
public class SellerDashboardController {

    private final SellerRepository sellerRepository;
    private final ProductRepository productRepository;

    public SellerDashboardController(
            SellerRepository sellerRepository,
            ProductRepository productRepository) {

        this.sellerRepository = sellerRepository;
        this.productRepository = productRepository;
    }

    @GetMapping("/me/dashboard")
    public ResponseEntity<?> getMyDashboard(
            Authentication authentication) {

        String email = getAuthenticatedEmail(authentication);

        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Seller login is required.");
        }

        Seller seller = sellerRepository.findByEmail(email);

        if (seller == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Seller account not found for this login.");
        }

        return buildDashboard(seller);
    }

    @GetMapping("/{sellerId}/dashboard")
    public ResponseEntity<?> getDashboard(
            @PathVariable String sellerId,
            Authentication authentication) {

        String email = getAuthenticatedEmail(authentication);

        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Login is required.");
        }

        Seller seller = sellerRepository.findById(sellerId)
                .orElse(null);

        if (seller == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Seller account not found.");
        }

        boolean isOwner = seller.getEmail() != null
                && seller.getEmail().trim().equalsIgnoreCase(email);

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(authority.getAuthority())
                        || "ADMIN".equals(authority.getAuthority()));

        if (!isOwner && !isAdmin) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You are not authorized to access this seller dashboard.");
        }

        return buildDashboard(seller);
    }

    private String getAuthenticatedEmail(
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().trim().isEmpty()) {

            return null;
        }

        return authentication.getName().trim().toLowerCase();
    }

    private ResponseEntity<Map<String, Object>> buildDashboard(
            Seller seller) {

        List<Product> products =
                productRepository.findBySellerIdAndActiveTrue(
                        seller.getId());

        long totalStock = 0;
        long lowStockProducts = 0;
        long featuredProducts = 0;

        for (Product product : products) {

            int stock = product.getStock();

            totalStock += stock;

            if (stock <= 10) {
                lowStockProducts++;
            }

            if (product.isFeatured()) {
                featuredProducts++;
            }
        }

        Map<String, Object> dashboard = new LinkedHashMap<>();

        dashboard.put("sellerId", seller.getId());
        dashboard.put("sellerName", seller.getName());
        dashboard.put("sellerEmail", seller.getEmail());

        dashboard.put("totalProducts", products.size());
        dashboard.put("totalStock", totalStock);
        dashboard.put("lowStockProducts", lowStockProducts);
        dashboard.put("featuredProducts", featuredProducts);
        dashboard.put("products", products);

        return ResponseEntity.ok(dashboard);
    }
}
