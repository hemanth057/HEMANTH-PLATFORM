package in.stonedelivery.product;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/marketplace/checkout")
public class MarketplaceCheckoutController {

    private final CartRepository cartRepository;

    public MarketplaceCheckoutController(
            CartRepository cartRepository) {

        this.cartRepository = cartRepository;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> getCheckout(
            @PathVariable String userId) {

        Cart cart =
                cartRepository.findByUserId(userId)
                        .orElse(null);

        if (cart == null
                || cart.getItems() == null
                || cart.getItems().isEmpty()) {

            return new ResponseEntity<>(
                    HttpStatus.BAD_REQUEST);
        }

        Map<String, Object> checkout =
                new LinkedHashMap<>();

        checkout.put("userId", userId);
        checkout.put("items", cart.getItems());
        checkout.put("subtotalPaise",
                cart.getTotalPaise());
        checkout.put("deliveryChargePaise", 0);
        checkout.put("discountPaise", 0);
        checkout.put("totalPaise",
                cart.getTotalPaise());

        return new ResponseEntity<>(
                checkout,
                HttpStatus.OK);
    }
}