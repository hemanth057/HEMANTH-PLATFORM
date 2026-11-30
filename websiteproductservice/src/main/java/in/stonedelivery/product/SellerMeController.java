
package in.stonedelivery.product;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sellers")
public class SellerMeController {

    private final SellerRepository sellerRepository;

    public SellerMeController(SellerRepository sellerRepository) {
        this.sellerRepository = sellerRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMySellerAccount(
            Authentication authentication) {

        if (!isAuthenticated(authentication)) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Seller login is required.");
        }

        String email = authentication.getName()
                .trim()
                .toLowerCase();

        Seller seller = sellerRepository.findByEmail(email);

        if (seller == null) {
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message",
                    "Seller account not found for this login.");

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(response);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("sellerId", seller.getId());
        response.put("name", seller.getName());
        response.put("email", seller.getEmail());
        response.put("mobile", seller.getMobile());
        response.put("address", seller.getAddress());

        return ResponseEntity.ok(response);
    }

    private boolean isAuthenticated(
            Authentication authentication) {

        return authentication != null
                && authentication.isAuthenticated()
                && authentication.getName() != null
                && !authentication.getName().trim().isEmpty();
    }
}
