package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/local-delivery/marketplace-orders")
public class MarketplaceDeliveryOrderController {

    private final MarketplaceDeliveryOrderRepository repository;
    private final MongoTemplate mongoTemplate;
    private final SellerRepository sellerRepository;

    public MarketplaceDeliveryOrderController(
            MarketplaceDeliveryOrderRepository repository,
            MongoTemplate mongoTemplate,
            SellerRepository sellerRepository) {
        this.repository = repository;
        this.mongoTemplate = mongoTemplate;
        this.sellerRepository = sellerRepository;
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody MarketplaceDeliveryOrder order,
            Authentication authentication) {

        if (!isCustomer(authentication)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please log in before creating a delivery order."));
        }

        if (order == null
                || blank(order.getOrderId())
                || blank(order.getServiceType())
                || blank(order.getDeliveryAddress())) {

            return ResponseEntity.badRequest().body(
                    Map.of("message",
                            "orderId, serviceType and deliveryAddress are required"));
        }

        order.setOrderId(order.getOrderId().trim());
        order.setCustomerId(authentication.getName().trim().toLowerCase(Locale.ROOT));
        order.setServiceType(
                order.getServiceType().trim().toUpperCase(Locale.ROOT));

        if (repository.findByOrderId(order.getOrderId()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of("message",
                            "Delivery already exists for this order"));
        }

        order.setId(null);
        order.setStatus("REQUESTED");

        // Restaurant demo orders are linked to a seller account when the
        // restaurant name matches a registered HEMANTH seller/business.
        if ("RESTAURANT".equals(order.getServiceType())) {
            String merchantName = order.getPickupAddress() == null
                    ? ""
                    : order.getPickupAddress().split(",", 2)[0].trim();
            Seller restaurantSeller = blank(merchantName)
                    ? null
                    : sellerRepository.findFirstByBusinessNameIgnoreCase(merchantName);
            if (restaurantSeller == null && !blank(merchantName)) {
                restaurantSeller = sellerRepository.findFirstByNameIgnoreCase(merchantName);
            }
            if (restaurantSeller != null && restaurantSeller.isActive()) {
                MarketplaceDeliveryOrder.SellerPickup pickup =
                        new MarketplaceDeliveryOrder.SellerPickup();
                pickup.setSellerId(restaurantSeller.getId());
                pickup.setSellerName(blank(restaurantSeller.getBusinessName())
                        ? restaurantSeller.getName()
                        : restaurantSeller.getBusinessName());
                pickup.setSellerPhone(restaurantSeller.getMobile());
                pickup.setPickupAddress(blank(restaurantSeller.getAddress())
                        ? order.getPickupAddress()
                        : restaurantSeller.getAddress());
                pickup.setStatus("AWAITING_SELLER");
                pickup.setItems(order.getItems() == null
                        ? new ArrayList<>()
                        : new ArrayList<>(order.getItems()));
                pickup.setUpdatedAt(Instant.now());
                order.setSellerPickups(List.of(pickup));
                order.setStatus("AWAITING_SELLER");
            }
        }

        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(repository.save(order));
    }

    @GetMapping("/available")
    public Object available() {
        return repository.findByStatusInOrderByCreatedAtAsc(
                java.util.List.of("REQUESTED", "READY_FOR_PICKUP"));
    }

    @GetMapping("/partner/{partnerId}")
    public Object partnerOrders(@PathVariable String partnerId) {
        return repository.findByDeliveryPartnerIdOrderByCreatedAtDesc(
                partnerId);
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
        if (blank(partnerId)) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "deliveryPartnerId is required"));
        }

        Query claimQuery = Query.query(
                Criteria.where("orderId").is(orderId)
                        .and("status").in("REQUESTED", "READY_FOR_PICKUP"));
        Update claimUpdate = new Update()
                .set("status", "ACCEPTED")
                .set("deliveryPartnerId", partnerId.trim())
                .set("updatedAt", Instant.now());

        MarketplaceDeliveryOrder claimed = mongoTemplate.findAndModify(
                claimQuery, claimUpdate,
                FindAndModifyOptions.options().returnNew(true),
                MarketplaceDeliveryOrder.class);

        if (claimed == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of("message",
                            "This delivery is no longer available. Refresh the list."));
        }

        try {
            if (body.get("distanceKm") != null) claimed.setDistanceKm(Double.valueOf(body.get("distanceKm")));
            if (body.get("deliveryCharge") != null) claimed.setDeliveryCharge(Double.valueOf(body.get("deliveryCharge")));
        } catch (NumberFormatException ignored) {
            // Ignore malformed optional quote fields; the delivery claim remains valid.
        }
        claimed.setUpdatedAt(Instant.now());
        return ResponseEntity.ok(repository.save(claimed));
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<?> status(
            @PathVariable String orderId,
            @RequestBody Map<String, String> body) {

        String status = body == null ? null : body.get("status");
        String partnerId = body == null ? null : body.get("deliveryPartnerId");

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

        return update(orderId, status.toUpperCase(Locale.ROOT), partnerId);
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

        String current = order.getStatus();
        boolean validTransition =
                ("ACCEPTED".equals(current) && "PICKED_UP".equals(status))
                || ("PICKED_UP".equals(current) && "OUT_FOR_DELIVERY".equals(status))
                || ("OUT_FOR_DELIVERY".equals(current)
                        && ("DELIVERED".equals(status) || "NOT_DELIVERED".equals(status)))
                || (Set.of("ACCEPTED", "PICKED_UP", "OUT_FOR_DELIVERY")
                        .contains(current) && "CANCELLED".equals(status));

        if (!validTransition || blank(order.getDeliveryPartnerId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of("message", "Invalid delivery status transition."));
        }

        if (!blank(partnerId)
                && !order.getDeliveryPartnerId().equals(partnerId.trim())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    Map.of("message", "This delivery belongs to another partner."));
        }

        Query query = Query.query(
                Criteria.where("orderId").is(orderId)
                        .and("status").is(current)
                        .and("deliveryPartnerId").is(order.getDeliveryPartnerId()));
        Update change = new Update()
                .set("status", status)
                .set("updatedAt", Instant.now());

        MarketplaceDeliveryOrder updated = mongoTemplate.findAndModify(
                query, change,
                FindAndModifyOptions.options().returnNew(true),
                MarketplaceDeliveryOrder.class);

        if (updated == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of("message", "The delivery changed. Refresh and try again."));
        }
        return ResponseEntity.ok(updated);
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }
}