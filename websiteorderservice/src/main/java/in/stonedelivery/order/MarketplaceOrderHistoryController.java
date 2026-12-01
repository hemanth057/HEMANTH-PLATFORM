
package in.stonedelivery.order;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/marketplace/orders")
public class MarketplaceOrderHistoryController {

    private final MarketplaceOrderRepository repository;

    public MarketplaceOrderHistoryController(
            MarketplaceOrderRepository repository) {
        this.repository = repository;
    }

    /*
     * GET /api/marketplace/orders/my
     *
     * Returns only the authenticated customer's grocery orders.
     */
    @GetMapping("/my")
    public ResponseEntity<?> getMyOrders(
            Authentication authentication) {

        if (!isAuthenticated(authentication)) {
            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in to view your grocery orders.");
        }

        String customerEmail =
                authentication.getName().trim();

        List<MarketplaceOrder> orders =
                repository.findByCustomerEmailOrderByCreatedAtDesc(
                        customerEmail);

        return ResponseEntity.ok(orders);
    }

    /*
     * GET /api/marketplace/orders/{id}
     *
     * Returns one order only when it belongs to the logged-in customer.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(
            @PathVariable String id,
            Authentication authentication) {

        if (!isAuthenticated(authentication)) {
            return error(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in to view this grocery order.");
        }

        String customerEmail =
                authentication.getName().trim();

        Optional<MarketplaceOrder> optionalOrder =
                repository.findById(id);

        if (optionalOrder.isEmpty()) {
            return error(
                    HttpStatus.NOT_FOUND,
                    "Grocery order not found.");
        }

        MarketplaceOrder order = optionalOrder.get();

        if (order.getCustomerEmail() == null
                || !customerEmail.equalsIgnoreCase(
                        order.getCustomerEmail().trim())) {

            return error(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to view this order.");
        }

        return ResponseEntity.ok(order);
    }

    /**
     * Returns this customer's orders created by the authenticated marketplace
     * checkout (the cart/checkout flow uses the same customer email identity).
     */
    @GetMapping("/customer-history")
    public ResponseEntity<?> getMyMarketplaceHistory(
            Authentication authentication) {
        if (!isAuthenticated(authentication)) {
            return error(HttpStatus.UNAUTHORIZED,
                    "Please log in to view your marketplace orders.");
        }
        String customerEmail = authentication.getName().trim();
        return ResponseEntity.ok(
                repository.findByCustomerEmailOrderByCreatedAtDesc(customerEmail));
    }

    private boolean isAuthenticated(
            Authentication authentication) {

        return authentication != null
                && authentication.isAuthenticated()
                && authentication.getName() != null
                && !authentication.getName().isBlank();
    }

    private ResponseEntity<Map<String, Object>> error(
            HttpStatus status,
            String message) {

        return ResponseEntity.status(status).body(
                Map.of(
                        "success", false,
                        "message", message
                )
        );
    }
}
