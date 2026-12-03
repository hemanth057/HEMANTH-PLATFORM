package in.stonedelivery.product;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/local-delivery/marketplace-orders")
public class MarketplaceDeliveryOrderController {

    private final MarketplaceDeliveryOrderRepository repository;

    public MarketplaceDeliveryOrderController(
            MarketplaceDeliveryOrderRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody MarketplaceDeliveryOrder order,
            Authentication authentication) {

        // Restaurant marketplace checkout is a guest-capable demo checkout.
        // A stale browser JWT must not block a public checkout submission.
        if (order == null
                || blank(order.getOrderId())
                || blank(order.getServiceType())
                || blank(order.getCustomerName())
                || blank(order.getPhone())
                || blank(order.getDeliveryAddress())) {

            return ResponseEntity.badRequest().body(
                    Map.of("message",
                            "orderId, serviceType and deliveryAddress are required"));
        }

        order.setOrderId(order.getOrderId().trim());
        String authenticatedCustomer = isCustomer(authentication)
                ? authentication.getName().trim().toLowerCase(Locale.ROOT)
                : null;
        // Never trust a customer ID supplied by the browser for guest orders.
        order.setCustomerId(authenticatedCustomer != null
                ? authenticatedCustomer
                : "guest-" + UUID.randomUUID());
        order.setCustomerName(order.getCustomerName().trim());
        order.setPhone(order.getPhone().trim());
        order.setDeliveryAddress(order.getDeliveryAddress().trim());
        order.setServiceType(
                order.getServiceType().trim().toUpperCase(Locale.ROOT));

        if (repository.findByOrderId(order.getOrderId()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of("message",
                            "Delivery already exists for this order"));
        }

        order.setId(null);
        order.setStatus("REQUESTED");
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(repository.save(order));
    }

    // Public marketplace orders are intentionally not exposed to anonymous users.
    // The assigned delivery partner must have a valid CUSTOMER/ADMIN token.
    @GetMapping("/available")
    public ResponseEntity<?> available(Authentication authentication) {
        if (!isCustomer(authentication)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please log in to view available delivery orders."));
        }
        return ResponseEntity.ok(repository.findByStatusOrderByCreatedAtAsc("REQUESTED"));
    }

    @GetMapping("/partner/{partnerId}")
    public ResponseEntity<?> partnerOrders(
            @PathVariable String partnerId,
            Authentication authentication) {
        if (!isCustomer(authentication)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please log in to view partner delivery orders."));
        }
        return ResponseEntity.ok(repository.findByDeliveryPartnerIdOrderByCreatedAtDesc(
                partnerId));
    }

    @GetMapping("/customer/my")
    public ResponseEntity<?> myCustomerHistory(Authentication authentication) {
        if (!isCustomer(authentication)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please log in to view your delivery history."));
        }
        return ResponseEntity.ok(repository.findByCustomerIdOrderByCreatedAtDesc(
                authentication.getName().trim()));
    }

    private boolean isCustomer(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
                && authentication.getName() != null
                && !authentication.getName().isBlank();
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<?> byOrder(@PathVariable String orderId) {
        return repository.findByOrderId(orderId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{orderId}/accept")
    public ResponseEntity<?> accept(
            @PathVariable String orderId,
            @RequestBody Map<String, String> body) {

        String partnerId = body == null ? null : body.get("deliveryPartnerId");
        ResponseEntity<?> response = update(orderId, "ACCEPTED", partnerId);
        if (response.getStatusCode().is2xxSuccessful()) {
            MarketplaceDeliveryOrder order = repository.findByOrderId(orderId).orElse(null);
            if (order != null && body != null) {
                try { if (body.get("distanceKm") != null) order.setDistanceKm(Double.valueOf(body.get("distanceKm"))); } catch (NumberFormatException ignored) { }
                try { if (body.get("deliveryCharge") != null) order.setDeliveryCharge(Double.valueOf(body.get("deliveryCharge"))); } catch (NumberFormatException ignored) { }
                order.setUpdatedAt(Instant.now());
                repository.save(order);
                return ResponseEntity.ok(order);
            }
        }
        return response;
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<?> status(
            @PathVariable String orderId,
            @RequestBody Map<String, String> body) {

        String status = body == null ? null : body.get("status");

        if (status == null
                || !Set.of(
                        "PICKED_UP",
                        "OUT_FOR_DELIVERY",
                        "DELIVERED",
                        "NOT_DELIVERED",
                        "CANCELLED")
                .contains(status.toUpperCase(Locale.ROOT))) {

            return ResponseEntity.badRequest().body(
                    Map.of("message", "Unsupported delivery status"));
        }

        return update(orderId, status.toUpperCase(Locale.ROOT), null);
    }

    private ResponseEntity<?> update(
            String orderId,
            String status,
            String partnerId) {

        MarketplaceDeliveryOrder order =
                repository.findByOrderId(orderId).orElse(null);

        if (order == null) {
            return ResponseEntity.notFound().build();
        }

        if ("ACCEPTED".equals(status)) {
            if (!"REQUESTED".equals(order.getStatus())
                    || blank(partnerId)) {

                return ResponseEntity.badRequest().body(
                        Map.of("message",
                                "Only requested orders can be accepted; deliveryPartnerId is required"));
            }

            order.setDeliveryPartnerId(partnerId.trim());
        }

        order.setStatus(status);
        order.setUpdatedAt(Instant.now());

        return ResponseEntity.ok(repository.save(order));
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }
}