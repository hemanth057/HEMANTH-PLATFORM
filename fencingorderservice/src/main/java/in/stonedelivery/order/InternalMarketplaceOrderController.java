package in.stonedelivery.order;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/marketplace-orders")
public class InternalMarketplaceOrderController {

    private final MarketplaceOrderRepository repository;
    private final OrderEventPublisher eventPublisher;
    private final String internalServiceKey;

    public InternalMarketplaceOrderController(
            MarketplaceOrderRepository repository,
            OrderEventPublisher eventPublisher,
            @Value("${app.internal.service-key}")
            String internalServiceKey) {

        this.repository = repository;
        this.eventPublisher = eventPublisher;
        this.internalServiceKey = internalServiceKey;
    }

    @PostMapping
    public ResponseEntity<?> createMarketplaceOrder(
            @RequestHeader(
                    value = "X-Internal-Service-Key",
                    required = false)
            String providedServiceKey,

            @RequestBody
            MarketplaceOrderRequest request) {

        // Verify service-to-service authentication.
        if (providedServiceKey == null
                || !internalServiceKey.equals(providedServiceKey)) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message",
                            "Invalid internal service credentials."));
        }

        if (request == null
                || blank(request.getCustomerEmail())
                || blank(request.getCustomerName())
                || blank(request.getPhone())
                || blank(request.getAddress())
                || request.getItems() == null
                || request.getItems().isEmpty()) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Customer details and order items are required."));
        }

        MarketplaceOrder order = new MarketplaceOrder();

        order.setCustomerEmail(
                request.getCustomerEmail().trim().toLowerCase());

        order.setCustomerName(request.getCustomerName().trim());
        order.setPhone(request.getPhone().trim());
        order.setAddress(request.getAddress().trim());

        List<MarketplaceOrder.Item> items = new ArrayList<>();

        long subtotalPaise = 0;

        try {
            for (MarketplaceOrder.Item item : request.getItems()) {

                if (item == null
                        || blank(item.getProductId())
                        || blank(item.getProductName())
                        || item.getQuantity() <= 0
                        || item.getPricePaise() <= 0) {

                    return ResponseEntity.badRequest()
                            .body(Map.of(
                                    "message",
                                    "An order item is invalid."));
                }

                long lineTotal = Math.multiplyExact(
                        item.getPricePaise(),
                        (long) item.getQuantity());

                subtotalPaise = Math.addExact(
                        subtotalPaise,
                        lineTotal);

                MarketplaceOrder.Item savedItem =
                        new MarketplaceOrder.Item();

                savedItem.setProductId(item.getProductId().trim());
                savedItem.setProductName(item.getProductName().trim());
                savedItem.setImageUrl(item.getImageUrl());
                savedItem.setQuantity(item.getQuantity());
                savedItem.setPricePaise(item.getPricePaise());

                items.add(savedItem);
            }

        } catch (ArithmeticException exception) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Order amount is too large."));
        }

        order.setItems(items);

        order.setSubtotalPaise(subtotalPaise);

        // These are server-controlled values.
        order.setDeliveryChargePaise(0);
        order.setDiscountPaise(0);

        order.setTotalPaise(subtotalPaise);

        order.setCurrency("INR");
        order.setStatus("PENDING_PAYMENT");
        order.setPaymentStatus("PENDING");

        Instant now = Instant.now();

        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        MarketplaceOrder savedOrder =
                repository.save(order);

        eventPublisher.publishMarketplaceOrderCreated(savedOrder);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedOrder);
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static class MarketplaceOrderRequest {

        private String customerEmail;
        private String customerName;
        private String phone;
        private String address;
        private List<MarketplaceOrder.Item> items;

        public MarketplaceOrderRequest() {
        }

        public String getCustomerEmail() {
            return customerEmail;
        }

        public void setCustomerEmail(String customerEmail) {
            this.customerEmail = customerEmail;
        }

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public List<MarketplaceOrder.Item> getItems() {
            return items;
        }

        public void setItems(List<MarketplaceOrder.Item> items) {
            this.items = items;
        }
    }
}