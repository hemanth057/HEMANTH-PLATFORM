package in.stonedelivery.order;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository repository;
    private final RestTemplate restTemplate;
    private final String productServiceUrl;
    private final OrderEventPublisher eventPublisher;

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "RECEIVED",
            "CONFIRMED",
            "PROCESSING",
            "DISPATCHED",
            "DELIVERED",
            "CANCELLED");

    public OrderController(
            OrderRepository repository,
            OrderEventPublisher eventPublisher,
            @Value("${app.product-service.url:http://localhost:8084}")
            String productServiceUrl) {

        this.repository = repository;
        this.eventPublisher = eventPublisher;
        this.restTemplate = new RestTemplate();
        this.productServiceUrl = productServiceUrl;
    }

    // Create an order using a price calculated by Product Service.
    @PostMapping
    public ResponseEntity<?> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            Authentication authentication) {

        URI quoteUri = UriComponentsBuilder
                .fromUriString(productServiceUrl)
                .path("/api/products/quote")
                .queryParam("productId", request.getProductId())
                .queryParam("quantity", request.getQuantity())
                .queryParam("distanceKm", request.getDistanceKm())
                .build()
                .encode()
                .toUri();

        ProductQuoteResponse quote;

        try {
            quote = restTemplate.getForObject(
                    quoteUri,
                    ProductQuoteResponse.class);

        } catch (RestClientException exception) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of(
                            "message",
                            "Could not obtain a price quote. "
                                    + "Check that the Product Service "
                                    + "is running on port 8084."));
        }

        if (quote == null
                || quote.getProductId() == null
                || !quote.getProductId().equals(request.getProductId())
                || quote.getProductName() == null
                || quote.getSize() == null
                || quote.getFinalPricePerStone() == null
                || quote.getTotalPrice() == null
                || quote.getDistanceKm() == null
                || quote.getCurrency() == null
                || !"INR".equals(quote.getCurrency())
                || quote.getFinalPricePerStone()
                        .compareTo(BigDecimal.ZERO) <= 0
                || quote.getTotalPrice()
                        .compareTo(BigDecimal.ZERO) <= 0
                || quote.getQuantity() == null
                || !quote.getQuantity().equals(request.getQuantity())) {

            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of(
                            "message",
                            "The Product Service returned an invalid quote. "
                                    + "No order was saved."));
        }

        OrderRecord order = new OrderRecord();

        // Identity is taken from the authenticated customer.
        order.setCustomerEmail(authentication.getName());

        // Product and pricing data come from Product Service.
        order.setProductId(quote.getProductId());
        order.setProductName(quote.getProductName());
        order.setQuantity(quote.getQuantity());
        order.setSize(quote.getSize());
        order.setDistanceKm(quote.getDistanceKm());
        order.setPricePerStone(quote.getFinalPricePerStone());
        order.setTotalPrice(quote.getTotalPrice());
        order.setCurrency(quote.getCurrency());

        order.setDeliveryTown(request.getDeliveryTown());
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setNotes(request.getNotes());

        order.setStatus("RECEIVED");
        order.setPaymentStatus("PENDING");
        order.setCreatedAt(Instant.now());

        // Save first, then publish the event.
        OrderRecord saved = repository.save(order);
        eventPublisher.publishOrderCreated(saved);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(saved);
    }

    // A customer can view only their own orders.
    @GetMapping("/my")
    public List<OrderRecord> getMyOrders(
            Authentication authentication) {

        return repository.findByCustomerEmailOrderByCreatedAtDesc(
                authentication.getName());
    }

    // Only ADMIN can list all orders.
    @GetMapping("/admin/all")
    public ResponseEntity<?> getAllOrdersForAdmin(
            Authentication authentication) {

        boolean isAdmin = authentication != null
                && authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority()
                                        .equals("ROLE_ADMIN"));

        if (!isAdmin) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            "Administrator access is required."));
        }

        return ResponseEntity.ok(repository.findAll());
    }

    // Customers can view their own orders; admins can view any order.
    @GetMapping("/{id}")
    public ResponseEntity<OrderRecord> getOrderById(
            @PathVariable String id,
            Authentication authentication) {

        OrderRecord order = repository.findById(id).orElse(null);

        if (order == null) {
            return ResponseEntity.notFound().build();
        }

        boolean isAdmin = authentication != null
                && authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority()
                                        .equals("ROLE_ADMIN"));

        boolean isOwner = authentication != null
                && order.getCustomerEmail() != null
                && order.getCustomerEmail().equalsIgnoreCase(
                        authentication.getName());

        if (!isAdmin && !isOwner) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(order);
    }

    // Only ADMIN can update order status.
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrderStatusRequest request,
            Authentication authentication) {

        boolean isAdmin = authentication != null
                && authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority()
                                        .equals("ROLE_ADMIN"));

        if (!isAdmin) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            "Administrator access is required."));
        }

        String requestedStatus = request.getStatus();

        if (requestedStatus == null || requestedStatus.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Status is required."));
        }

        String status = requestedStatus
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!ALLOWED_STATUSES.contains(status)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid order status."));
        }

        OrderRecord order = repository.findById(id).orElse(null);

        if (order == null) {
            return ResponseEntity.notFound().build();
        }

        order.setStatus(status);

        OrderRecord saved = repository.save(order);
        eventPublisher.publishOrderStatusChanged(saved);

        return ResponseEntity.ok(saved);
    }

    // Maps the quote returned by Product Service.
    public static class ProductQuoteResponse {

        private String productId;
        private String productName;
        private String size;
        private Integer quantity;
        private BigDecimal distanceKm;
        private BigDecimal finalPricePerStone;
        private BigDecimal totalPrice;
        private String currency;

        public ProductQuoteResponse() {
        }

        public String getProductId() {
            return productId;
        }

        public void setProductId(String productId) {
            this.productId = productId;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public String getSize() {
            return size;
        }

        public void setSize(String size) {
            this.size = size;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public BigDecimal getDistanceKm() {
            return distanceKm;
        }

        public void setDistanceKm(BigDecimal distanceKm) {
            this.distanceKm = distanceKm;
        }

        public BigDecimal getFinalPricePerStone() {
            return finalPricePerStone;
        }

        public void setFinalPricePerStone(
                BigDecimal finalPricePerStone) {
            this.finalPricePerStone = finalPricePerStone;
        }

        public BigDecimal getTotalPrice() {
            return totalPrice;
        }

        public void setTotalPrice(BigDecimal totalPrice) {
            this.totalPrice = totalPrice;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }
    }
}