
package in.stonedelivery.product;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/marketplace/orders")
public class MarketplaceOrderController {

    private final CartRepository cartRepository;
    private final RestTemplate restTemplate;

    @Value("${app.internal.service-key:}")
    private String internalServiceKey;

    @Value("${app.marketplace.order-service-url:http://localhost:8085}")
    private String orderServiceUrl;

    public MarketplaceOrderController(
            CartRepository cartRepository) {

        this.cartRepository = cartRepository;
        this.restTemplate = new RestTemplate();
    }

    /*
     * POST /api/marketplace/orders
     *
     * Creates a permanent grocery marketplace order
     * in the existing Order Service.
     *
     * Customer identity comes from the authenticated JWT.
     */

    @PostMapping
    public ResponseEntity<?> createOrder(
            Authentication authentication,
            @RequestBody OrderRequest request) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().trim().isEmpty()) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message",
                            "Please log in before placing your order."));
        }

        String customerEmail = authentication.getName()
                .trim()
                .toLowerCase();

        if (request == null
                || blank(request.getCustomerName())
                || blank(request.getPhone())
                || blank(request.getAddress())) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Customer name, phone and delivery address are required."));
        }

        if (internalServiceKey == null
                || internalServiceKey.trim().isEmpty()) {

            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "message",
                            "Order service authentication is not configured. Set INTERNAL_SERVICE_KEY."));
        }

        Cart cart = cartRepository.findByUserId(customerEmail)
                .orElse(null);

        if (cart == null
                || cart.getItems() == null
                || cart.getItems().isEmpty()) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Your grocery cart is empty."));
        }

        List<OrderItemRequest> orderItems = new ArrayList<>();

        try {
            for (Cart.CartItem cartItem : cart.getItems()) {

                if (cartItem == null
                        || blank(cartItem.getProductId())
                        || blank(cartItem.getProductName())
                        || cartItem.getQuantity() <= 0
                        || cartItem.getPricePaise() <= 0) {

                    return ResponseEntity.badRequest()
                            .body(Map.of(
                                    "message",
                                    "Your cart contains an invalid product. Please refresh your cart."));
                }

                OrderItemRequest item = new OrderItemRequest();

                item.setProductId(cartItem.getProductId());
                item.setProductName(cartItem.getProductName());
                item.setImageUrl(cartItem.getImageUrl());
                item.setQuantity(cartItem.getQuantity());
                item.setPricePaise(cartItem.getPricePaise());

                orderItems.add(item);
            }

        } catch (RuntimeException exception) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Unable to prepare your grocery order."));
        }

        MarketplaceOrderRequest orderRequest =
                new MarketplaceOrderRequest();

        orderRequest.setCustomerEmail(customerEmail);
        orderRequest.setCustomerName(
                request.getCustomerName().trim());
        orderRequest.setPhone(request.getPhone().trim());
        orderRequest.setAddress(request.getAddress().trim());
        orderRequest.setItems(orderItems);

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(
                "X-Internal-Service-Key",
                internalServiceKey.trim());

        HttpEntity<MarketplaceOrderRequest> entity =
                new HttpEntity<>(orderRequest, headers);

        String endpoint = orderServiceUrl
                .replaceAll("/+$", "")
                + "/api/internal/marketplace-orders";

        try {

            ResponseEntity<Map> response = restTemplate.exchange(
                    endpoint,
                    HttpMethod.POST,
                    entity,
                    Map.class);

            /*
             * Do not clear the cart here.
             *
             * Payment has not yet been completed.
             * The cart will be cleared only after verified payment.
             */

            return ResponseEntity
                    .status(response.getStatusCode())
                    .body(response.getBody());

        } catch (HttpStatusCodeException exception) {

            return ResponseEntity
                    .status(exception.getStatusCode())
                    .body(Map.of(
                            "message",
                            "Order Service rejected the grocery order.",
                            "orderServiceResponse",
                            safeBody(exception.getResponseBodyAsString())));

        } catch (RestClientException exception) {

            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "message",
                            "Cannot connect to Order Service. Check that it is running on port 8085.",
                            "details",
                            exception.getMessage() == null
                                    ? "Connection failed."
                                    : exception.getMessage()));
        }
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String safeBody(String value) {
        if (value == null || value.isBlank()) {
            return "No additional details.";
        }

        return value.length() > 1000
                ? value.substring(0, 1000)
                : value;
    }

    public static class OrderRequest {

        private String customerName;
        private String phone;
        private String address;

        public OrderRequest() {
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
    }

    public static class MarketplaceOrderRequest {

        private String customerEmail;
        private String customerName;
        private String phone;
        private String address;
        private List<OrderItemRequest> items;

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

        public List<OrderItemRequest> getItems() {
            return items;
        }

        public void setItems(List<OrderItemRequest> items) {
            this.items = items;
        }
    }

    public static class OrderItemRequest {

        private String productId;
        private String productName;
        private String imageUrl;
        private int quantity;
        private long pricePaise;

        public OrderItemRequest() {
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

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public long getPricePaise() {
            return pricePaise;
        }

        public void setPricePaise(long pricePaise) {
            this.pricePaise = pricePaise;
        }
    }
}
