package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonAlias;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/marketplace/demo-checkout")
public class DemoMarketplaceCheckoutController {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final MarketplaceDeliveryOrderRepository deliveryOrderRepository;
    private final MarketplaceSellerFulfilmentService sellerFulfilmentService;

    public DemoMarketplaceCheckoutController(
            CartRepository cartRepository,
            ProductRepository productRepository,
            MarketplaceDeliveryOrderRepository deliveryOrderRepository,
            MarketplaceSellerFulfilmentService sellerFulfilmentService) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.deliveryOrderRepository = deliveryOrderRepository;
        this.sellerFulfilmentService = sellerFulfilmentService;
    }

    @GetMapping("/categories")
    public ResponseEntity<?> getCheckoutCategories(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getName() == null || authentication.getName().isBlank()) {
            return error(HttpStatus.UNAUTHORIZED, "Please log in first.");
        }
        String email = authentication.getName().trim().toLowerCase(Locale.ROOT);
        Cart cart = cartRepository.findByUserId(email).orElse(null);
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, "Your cart is empty.");
        }
        Map<String, Map<String, Object>> groups = new LinkedHashMap<>();
        for (Cart.CartItem item : cart.getItems()) {
            if (item == null || (item.getItemType() != null && !"PRODUCT".equalsIgnoreCase(item.getItemType()))
                    || blank(item.getProductId())) continue;
            Product product = productRepository.findById(item.getProductId()).orElse(null);
            if (product == null || !product.isActive()) continue;
            String type = resolveServiceType(product.getCategory());
            if (type == null) continue;
            Map<String, Object> group = groups.computeIfAbsent(type, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("serviceType", k); m.put("label", serviceLabel(k)); m.put("itemCount", 0); m.put("totalPaise", 0L); m.put("items", new ArrayList<Map<String, Object>>());
                return m;
            });
            group.put("itemCount", ((Integer) group.get("itemCount")) + item.getQuantity());
            group.put("totalPaise", ((Long) group.get("totalPaise")) + product.getPricePaise() * item.getQuantity());
            @SuppressWarnings("unchecked") List<Map<String, Object>> groupedItems = (List<Map<String, Object>>) group.get("items");
            Map<String, Object> groupedItem = new LinkedHashMap<>();
            groupedItem.put("productId", product.getId()); groupedItem.put("name", product.getName());
            groupedItem.put("quantity", item.getQuantity()); groupedItem.put("pricePaise", product.getPricePaise());
            groupedItems.add(groupedItem);
        }
        return ResponseEntity.ok(groups.values());
    }

    @PostMapping("/complete")
    public ResponseEntity<?> completeDemoCheckout(
            Authentication authentication,
            @RequestBody(required = false) CheckoutRequest request) {

        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().isBlank()) {
            return error(HttpStatus.UNAUTHORIZED, "Please log in first.");
        }

        String email = authentication.getName().trim().toLowerCase(Locale.ROOT);
        Cart cart = cartRepository.findByUserId(email).orElse(null);
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, "Your cart is empty.");
        }
        if (request == null || blank(request.getCustomerName())
                || blank(request.getPhone()) || blank(request.getAddress())) {
            return error(HttpStatus.BAD_REQUEST,
                    "Customer name, phone, and delivery address are required.");
        }

        if (blank(request.getServiceType())) {
            return error(HttpStatus.BAD_REQUEST, "Select one service category to check out.");
        }
        String selectedType = request.getServiceType().trim().toUpperCase(Locale.ROOT);
        if (!List.of("GROCERY", "FASHION", "ELECTRONICS", "HOME_LIVING", "AGRICULTURE").contains(selectedType)) {
            return error(HttpStatus.BAD_REQUEST, "Invalid service category.");
        }

        List<MarketplaceDeliveryOrder.Item> deliveryItems = new ArrayList<>();
        List<String> deliveryProductIds = new ArrayList<>();
        List<Cart.CartItem> remainingItems = new ArrayList<>();
        int itemCount = 0;
        long amountPaise = 0;
        for (Cart.CartItem cartItem : cart.getItems()) {
            if (cartItem == null || (cartItem.getItemType() != null
                    && !"PRODUCT".equalsIgnoreCase(cartItem.getItemType()))) {
                remainingItems.add(cartItem);
                continue;
            }
            if (blank(cartItem.getProductId()) || cartItem.getQuantity() < 1) {
                return error(HttpStatus.BAD_REQUEST, "Cart contains an invalid product or quantity.");
            }
            Product product = productRepository.findById(cartItem.getProductId()).orElse(null);
            if (product == null || !product.isActive()) {
                return error(HttpStatus.CONFLICT, "A product in your cart is unavailable.");
            }
            String categoryType = resolveServiceType(product.getCategory());
            if (categoryType == null) {
                return error(HttpStatus.BAD_REQUEST, "Could not determine service type for product: " + product.getName());
            }
            if (selectedType.equals(categoryType)) {
                deliveryItems.add(new MarketplaceDeliveryOrder.Item(product.getName(), cartItem.getQuantity()));
                deliveryProductIds.add(product.getId());
                itemCount += cartItem.getQuantity();
                amountPaise += product.getPricePaise() * cartItem.getQuantity();
            } else {
                remainingItems.add(cartItem);
            }
        }
        if (deliveryItems.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, "No items from the selected service are in your cart.");
        }
        String serviceType = selectedType;

        String orderId = "MKT-" + UUID.randomUUID().toString()
                .replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT);
        Instant now = Instant.now();

        MarketplaceDeliveryOrder delivery = new MarketplaceDeliveryOrder();
        delivery.setOrderId(orderId);
        delivery.setServiceType(serviceType);
        delivery.setCustomerId(email);
        delivery.setCustomerName(request.getCustomerName().trim());
        delivery.setPhone(request.getPhone().trim());
        delivery.setPickupAddress(serviceType + " Marketplace");
        delivery.setDeliveryAddress(request.getAddress().trim());
        delivery.setItems(deliveryItems);
        sellerFulfilmentService.attachSellerPickups(delivery, deliveryProductIds);
        delivery.setCreatedAt(now);
        delivery.setUpdatedAt(now);

        try {
            deliveryOrderRepository.save(delivery);
        } catch (RuntimeException ex) {
            return error(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to create the Local Delivery request. Your cart has not been cleared; please retry.");
        }

        cart.setItems(remainingItems);
        long remainingTotal = 0;
        for (Cart.CartItem remaining : remainingItems) {
            if (remaining != null && remaining.getQuantity() > 0) remainingTotal += remaining.getPricePaise() * remaining.getQuantity();
        }
        cart.setTotalPaise(remainingTotal);
        cartRepository.save(cart);

        Map<String, Object> receipt = new LinkedHashMap<>();
        receipt.put("orderId", orderId);
        receipt.put("receiptId", orderId);
        receipt.put("orderNumber", orderId);
        receipt.put("customerName", request.getCustomerName().trim());
        receipt.put("customerEmail", email);
        receipt.put("itemCount", itemCount);
        receipt.put("items", deliveryItems);
        receipt.put("amountPaise", amountPaise);
        receipt.put("currency", "INR");
        receipt.put("paymentMode", "DEMO_ONLY");
        receipt.put("paymentStatus", "DEMO_PAID");
        receipt.put("orderStatus", "CONFIRMED");
        receipt.put("serviceType", serviceType);
        receipt.put("deliveryStatus", "REQUESTED");
        receipt.put("message", "Demo checkout completed. No real money was collected.");
        receipt.put("completedAt", now.toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(receipt);
    }

    private String resolveServiceType(String category) {
        if (category == null) return null;
        String c = category.toLowerCase(Locale.ROOT);
        if (c.contains("grocery") || c.contains("daily need")) return "GROCERY";
        if (c.contains("agriculture") || c.contains("farm produce") || c.contains("farmer")) return "AGRICULTURE";
        if (c.contains("fashion") || c.contains("clothing") || c.contains("apparel")) return "FASHION";
        if (c.contains("electronic")) return "ELECTRONICS";
        if (c.contains("home") || c.contains("living") || c.contains("furniture")) return "HOME_LIVING";
        return null;
    }

    private String serviceLabel(String type) {
        switch (type) {
            case "GROCERY": return "Grocery";
            case "FASHION": return "Fashion";
            case "ELECTRONICS": return "Electronics";
            case "HOME_LIVING": return "Home Living";
            case "AGRICULTURE": return "Agriculture & Farm Produce";
            default: return type;
        }
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private ResponseEntity<?> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }

    public static class CheckoutRequest {
        private String customerName;
        @JsonAlias({"customerPhone", "mobileNumber", "phoneNumber"})
        private String phone;

        @JsonAlias({"deliveryAddress", "customerAddress"})
        private String address;
        private String serviceType;

        public CheckoutRequest() {}
        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getServiceType() { return serviceType; }
        public void setServiceType(String serviceType) { this.serviceType = serviceType; }
    }
}
