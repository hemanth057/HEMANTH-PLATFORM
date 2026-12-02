package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * Seller-only fulfilment controls for marketplace delivery orders.
 * Does not modify the original checkout/order/payment records.
 */
@RestController
@RequestMapping("/api/local-delivery/seller-orders")
public class MarketplaceSellerFulfilmentController {

    private final MarketplaceDeliveryOrderRepository deliveryRepository;
    private final SellerRepository sellerRepository;

    public MarketplaceSellerFulfilmentController(
            MarketplaceDeliveryOrderRepository deliveryRepository,
            SellerRepository sellerRepository) {
        this.deliveryRepository = deliveryRepository;
        this.sellerRepository = sellerRepository;
    }

    @GetMapping("/my")
    public ResponseEntity<?> myOrders(Authentication authentication) {
        Seller seller = authenticatedSeller(authentication);
        if (seller == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "A registered seller login is required."));
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (MarketplaceDeliveryOrder order : deliveryRepository.findAll()) {
            MarketplaceDeliveryOrder.SellerPickup pickup =
                    findSellerPickup(order, seller.getId());
            if (pickup == null) {
                continue;
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("orderId", order.getOrderId());
            row.put("serviceType", order.getServiceType());
            row.put("customerName", order.getCustomerName());
            row.put("customerPhone", order.getPhone());
            row.put("deliveryAddress", order.getDeliveryAddress());
            row.put("orderStatus", order.getStatus());
            row.put("sellerName", pickup.getSellerName());
            row.put("sellerPhone", pickup.getSellerPhone());
            row.put("pickupAddress", pickup.getPickupAddress());
            row.put("sellerStatus", pickup.getStatus());
            row.put("items", pickup.getItems());
            row.put("createdAt", order.getCreatedAt());
            row.put("updatedAt", pickup.getUpdatedAt());
            result.add(row);
        }
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<?> updateSellerStatus(
            @PathVariable String orderId,
            @RequestBody(required = false) Map<String, String> body,
            Authentication authentication) {

        Seller seller = authenticatedSeller(authentication);
        if (seller == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "A registered seller login is required."));
        }

        String nextStatus = body == null ? null : body.get("status");
        if (!StringUtils.hasText(nextStatus)
                || !List.of("ACCEPTED_BY_SELLER", "PREPARING", "READY_FOR_PICKUP")
                        .contains(nextStatus)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Unsupported seller order status."));
        }

        MarketplaceDeliveryOrder order =
                deliveryRepository.findByOrderId(orderId).orElse(null);
        if (order == null) {
            return ResponseEntity.notFound().build();
        }

        MarketplaceDeliveryOrder.SellerPickup pickup =
                findSellerPickup(order, seller.getId());
        if (pickup == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "This order is not assigned to your seller account."));
        }

        String current = pickup.getStatus();
        boolean valid =
                ("AWAITING_SELLER".equals(current) && "ACCEPTED_BY_SELLER".equals(nextStatus))
                || ("ACCEPTED_BY_SELLER".equals(current) && "PREPARING".equals(nextStatus))
                || ("PREPARING".equals(current) && "READY_FOR_PICKUP".equals(nextStatus));

        if (!valid) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message",
                            "Use the next step in order: accept, preparing, then ready for pickup."));
        }

        pickup.setStatus(nextStatus);
        pickup.setUpdatedAt(Instant.now());

        boolean allReady = order.getSellerPickups() != null
                && !order.getSellerPickups().isEmpty()
                && order.getSellerPickups().stream()
                        .allMatch(p -> "READY_FOR_PICKUP".equals(p.getStatus()));

        order.setStatus(allReady ? "READY_FOR_PICKUP" : "AWAITING_SELLER");
        order.setUpdatedAt(Instant.now());
        MarketplaceDeliveryOrder saved = deliveryRepository.save(order);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("orderId", saved.getOrderId());
        response.put("sellerStatus", pickup.getStatus());
        response.put("deliveryStatus", saved.getStatus());
        response.put("message", allReady
                ? "All sellers are ready. The order is now available to delivery agents."
                : "Seller progress saved. The delivery request will appear after all sellers are ready.");
        return ResponseEntity.ok(response);
    }

    private MarketplaceDeliveryOrder.SellerPickup findSellerPickup(
            MarketplaceDeliveryOrder order, String sellerId) {
        if (order == null || order.getSellerPickups() == null) {
            return null;
        }
        return order.getSellerPickups().stream()
                .filter(p -> sellerId.equals(p.getSellerId()))
                .findFirst()
                .orElse(null);
    }

    private Seller authenticatedSeller(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || !StringUtils.hasText(authentication.getName())) {
            return null;
        }
        Seller seller = sellerRepository.findByEmail(
                authentication.getName().trim().toLowerCase());
        return seller != null && seller.isActive() ? seller : null;
    }
}
