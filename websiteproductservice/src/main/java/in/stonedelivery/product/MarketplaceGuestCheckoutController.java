
package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/marketplace/guest-checkout")
public class MarketplaceGuestCheckoutController {

    private final ProductRepository productRepository;
    private final MongoTemplate mongoTemplate;
    private final MarketplaceSellerFulfilmentService sellerFulfilmentService;

    public MarketplaceGuestCheckoutController(
            ProductRepository productRepository,
            MongoTemplate mongoTemplate,
            MarketplaceSellerFulfilmentService sellerFulfilmentService) {

        this.productRepository = productRepository;
        this.mongoTemplate = mongoTemplate;
        this.sellerFulfilmentService = sellerFulfilmentService;
    }

    /*
     * Guest marketplace demo checkout.
     *
     * POST /api/marketplace/guest-checkout/demo/complete
     *
     * No real payment gateway is contacted.
     * Prices are always read from MongoDB.
     */
    @PostMapping("/demo/complete")
    public ResponseEntity<?> completeDemoCheckout(
            @RequestBody GuestCheckoutRequest request,
            Authentication authentication) {

        if (request == null) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    "Checkout information is required.");
        }

        String authenticatedEmail = null;
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getName() != null
                && !authentication.getName().isBlank()) {
            authenticatedEmail = authentication.getName().trim().toLowerCase();
        }

        if (blank(request.getCustomerName())
                || blank(request.getCustomerEmail())) {

            return error(
                    HttpStatus.BAD_REQUEST,
                    "Customer name and email are required.");
        }

        String customerName = request.getCustomerName().trim();
        String customerEmail =
                authenticatedEmail != null
                        ? authenticatedEmail
                        : request.getCustomerEmail().trim().toLowerCase();

        if (!customerEmail.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            return error(
                    HttpStatus.BAD_REQUEST,
                    "Please provide a valid email address.");
        }

        if (request.getItems() == null
                || request.getItems().isEmpty()) {

            return error(
                    HttpStatus.BAD_REQUEST,
                    "Your shopping cart is empty.");
        }

        if (request.getItems().size() > 50) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    "Too many products in one checkout.");
        }

        if (blank(request.getCheckoutRequestId())
                || request.getCheckoutRequestId().trim().length() > 100) {

            return error(
                    HttpStatus.BAD_REQUEST,
                    "A valid checkout request ID is required.");
        }

        String checkoutRequestId =
                request.getCheckoutRequestId().trim();

        /*
         * Return an existing order if this request was already completed.
         */
        MarketplaceGuestOrder existingOrder = mongoTemplate.findOne(
                Query.query(
                        Criteria.where("checkoutRequestId")
                                .is(checkoutRequestId)),
                MarketplaceGuestOrder.class);

        if (existingOrder != null) {
            createMarketplaceDeliveryIfMissing(existingOrder);
            return ResponseEntity.ok(buildResponse(existingOrder));
        }

        /*
         * Validate products and calculate totals using database prices.
         */
        List<MarketplaceGuestOrder.Item> orderItems =
                new ArrayList<>();

        long subtotalPaise = 0;

        try {
            for (GuestCheckoutItem requestedItem : request.getItems()) {

                if (requestedItem == null
                        || blank(requestedItem.getProductId())
                        || requestedItem.getQuantity() <= 0
                        || requestedItem.getQuantity() > 20) {

                    return error(
                            HttpStatus.BAD_REQUEST,
                            "Invalid product or quantity in checkout.");
                }

                Product product = productRepository.findById(
                        requestedItem.getProductId().trim()
                ).orElse(null);

                if (product == null || !product.isActive()) {
                    return error(
                            HttpStatus.NOT_FOUND,
                            "A selected product is unavailable.");
                }

                int quantity = requestedItem.getQuantity();

                if (quantity > product.getStock()) {
                    return error(
                            HttpStatus.CONFLICT,
                            "Insufficient stock for "
                                    + product.getName() + ".");
                }

                long pricePaise = product.getPricePaise();

                if (pricePaise < 0) {
                    return error(
                            HttpStatus.BAD_REQUEST,
                            "Invalid price for "
                                    + product.getName() + ".");
                }

                long lineTotal = Math.multiplyExact(
                        pricePaise,
                        (long) quantity);

                subtotalPaise = Math.addExact(
                        subtotalPaise,
                        lineTotal);

                MarketplaceGuestOrder.Item item =
                        new MarketplaceGuestOrder.Item();

                item.setProductId(product.getId());
                item.setProductName(product.getName());
                item.setBrand(product.getBrand());
                item.setSellerName(product.getSellerName());
                item.setCategory(product.getCategory());
                item.setUnit(product.getUnit());
                item.setPricePaise(pricePaise);
                item.setQuantity(quantity);
                item.setLineTotalPaise(lineTotal);

                if (product.getImages() != null
                        && !product.getImages().isEmpty()) {

                    item.setImageUrl(product.getImages().get(0));
                }

                orderItems.add(item);
            }

        } catch (ArithmeticException exception) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    "The order amount is too large.");
        }

        if (orderItems.isEmpty()) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    "No valid products were found.");
        }

        long deliveryChargePaise = 0;
        long totalPaise;

        try {
            totalPaise = Math.addExact(
                    subtotalPaise,
                    deliveryChargePaise);

        } catch (ArithmeticException exception) {
            return error(
                    HttpStatus.BAD_REQUEST,
                    "Order total exceeds the permitted amount.");
        }

        /*
         * Reserve stock atomically.
         * If any reservation fails, restore previously reserved stock.
         */
        List<StockReservation> reservations =
                new ArrayList<>();

        for (MarketplaceGuestOrder.Item item : orderItems) {

            Query stockQuery = Query.query(
                    Criteria.where("id")
                            .is(item.getProductId())
                            .and("active")
                            .is(true)
                            .and("stock")
                            .gte(item.getQuantity()));

            Update stockUpdate = new Update()
                    .inc("stock", -item.getQuantity());

            Product updatedProduct = mongoTemplate.findAndModify(
                    stockQuery,
                    stockUpdate,
                    FindAndModifyOptions.options().returnNew(true),
                    Product.class);

            if (updatedProduct == null) {

                rollbackStock(reservations);

                return error(
                        HttpStatus.CONFLICT,
                        "Stock changed during checkout for "
                                + item.getProductName()
                                + ". Please refresh your cart.");
            }

            reservations.add(
                    new StockReservation(
                            item.getProductId(),
                            item.getQuantity()));
        }

        /*
         * Create the marketplace guest order.
         */
        Instant now = Instant.now();

        MarketplaceGuestOrder order =
                new MarketplaceGuestOrder();

        order.setOrderNumber(
                "HEM-MKT-"
                        + UUID.randomUUID()
                                .toString()
                                .replace("-", "")
                                .substring(0, 12)
                                .toUpperCase());

        order.setCheckoutRequestId(checkoutRequestId);
        order.setCustomerName(customerName);
        order.setCustomerEmail(customerEmail);
        order.setPhone(safeValue(request.getPhone()));
        order.setAddress(safeValue(request.getAddress()));

        order.setItems(orderItems);

        order.setSubtotalPaise(subtotalPaise);
        order.setDeliveryChargePaise(deliveryChargePaise);
        order.setTotalPaise(totalPaise);

        order.setCurrency("INR");
        order.setPaymentMode("DEMO_ONLY");
        order.setPaymentStatus("DEMO_PAID");
        order.setOrderStatus("CONFIRMED");

        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        try {
            MarketplaceGuestOrder savedOrder =
                    mongoTemplate.save(order);

            // Create the Local Delivery request for the first successful checkout.
            createMarketplaceDeliveryIfMissing(savedOrder);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(buildResponse(savedOrder));

        } catch (RuntimeException exception) {

            rollbackStock(reservations);

            return error(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to save your order. "
                            + "Please retry with the same checkout request ID.");
        }
    }

    private void createMarketplaceDeliveryIfMissing(MarketplaceGuestOrder order) {
        if (order == null || blank(order.getOrderNumber())) {
            return;
        }

        String orderNumber = order.getOrderNumber().trim();
        MarketplaceDeliveryOrder existing = mongoTemplate.findOne(
                Query.query(Criteria.where("orderId").is(orderNumber)),
                MarketplaceDeliveryOrder.class);
        if (existing != null) {
            return;
        }

        String serviceType = resolveServiceType(order.getItems());
        if (serviceType == null) {
            return;
        }

        List<MarketplaceDeliveryOrder.Item> deliveryItems = new ArrayList<>();
        if (order.getItems() != null) {
            for (MarketplaceGuestOrder.Item item : order.getItems()) {
                if (item != null && !blank(item.getProductName()) && item.getQuantity() > 0) {
                    deliveryItems.add(new MarketplaceDeliveryOrder.Item(
                            item.getProductName(), item.getQuantity()));
                }
            }
        }

        MarketplaceDeliveryOrder delivery = new MarketplaceDeliveryOrder();
        delivery.setOrderId(orderNumber);
        delivery.setServiceType(serviceType);
        delivery.setCustomerId(order.getCustomerEmail());
        delivery.setCustomerName(order.getCustomerName());
        delivery.setPhone(order.getPhone());
        delivery.setPickupAddress("Marketplace seller pickup location");
        delivery.setDeliveryAddress(order.getAddress());
        delivery.setItems(deliveryItems);
        List<String> productIds = new ArrayList<>();
        if (order.getItems() != null) {
            for (MarketplaceGuestOrder.Item item : order.getItems()) {
                if (item != null && !blank(item.getProductId())) {
                    productIds.add(item.getProductId());
                }
            }
        }
        sellerFulfilmentService.attachSellerPickups(delivery, productIds);
        delivery.setCreatedAt(order.getCreatedAt() == null ? Instant.now() : order.getCreatedAt());
        delivery.setUpdatedAt(Instant.now());

        try {
            mongoTemplate.save(delivery);
        } catch (org.springframework.dao.DuplicateKeyException ignored) {
            // A concurrent checkout retry already created this delivery.
        }
    }

    private String resolveServiceType(List<MarketplaceGuestOrder.Item> items) {
        if (items == null || items.isEmpty()) {
            return null;
        }

        String resolved = null;
        for (MarketplaceGuestOrder.Item item : items) {
            if (item == null || blank(item.getCategory())) {
                return null;
            }

            String category = item.getCategory().toLowerCase();
            String type;
            if (category.contains("grocery")) {
                type = "GROCERY";
            } else if (category.contains("fashion") || category.contains("clothing")
                    || category.contains("apparel")) {
                type = "FASHION";
            } else if (category.contains("electronic")) {
                type = "ELECTRONICS";
            } else if (category.contains("home") || category.contains("living")
                    || category.contains("furniture")) {
                type = "HOME_LIVING";
            } else {
                return null;
            }

            if (resolved != null && !resolved.equals(type)) {
                return null;
            }
            resolved = type;
        }
        return resolved;
    }

    private void rollbackStock(
            List<StockReservation> reservations) {

        for (int i = reservations.size() - 1; i >= 0; i--) {

            StockReservation reservation = reservations.get(i);

            Query query = Query.query(
                    Criteria.where("id")
                            .is(reservation.productId));

            Update update = new Update()
                    .inc("stock", reservation.quantity);

            mongoTemplate.updateFirst(
                    query,
                    update,
                    Product.class);
        }
    }

    private Map<String, Object> buildResponse(
            MarketplaceGuestOrder order) {

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("orderId", order.getId());
        response.put("orderNumber", order.getOrderNumber());
        response.put("confirmationId", order.getOrderNumber());

        response.put("customerName", order.getCustomerName());
        response.put("customerEmail", order.getCustomerEmail());

        response.put("items", order.getItems());

        response.put("subtotalPaise", order.getSubtotalPaise());
        response.put(
                "deliveryChargePaise",
                order.getDeliveryChargePaise());

        response.put("amountPaise", order.getTotalPaise());

        response.put("currency", order.getCurrency());
        response.put("paymentMode", order.getPaymentMode());
        response.put("paymentStatus", order.getPaymentStatus());
        response.put("orderStatus", order.getOrderStatus());

        response.put(
                "message",
                "Demo payment completed successfully. "
                        + "No real money was collected.");

        response.put("completedAt", order.getCreatedAt());

        return response;
    }

    private ResponseEntity<Map<String, String>> error(
            HttpStatus status,
            String message) {

        return ResponseEntity.status(status)
                .body(Map.of("message", message));
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String safeValue(String value) {
        return value == null ? "" : value.trim();
    }

    private static class StockReservation {

        private final String productId;
        private final int quantity;

        private StockReservation(
                String productId,
                int quantity) {

            this.productId = productId;
            this.quantity = quantity;
        }
    }

    /*
     * MongoDB collection:
     * marketplace_guest_orders
     *
     * Kept separate from existing Grocery order records.
     */
    @Document(collection = "marketplace_guest_orders")
    public static class MarketplaceGuestOrder {

        @Id
        private String id;

        private String orderNumber;
        private String checkoutRequestId;

        private String customerName;
        private String customerEmail;
        private String phone;
        private String address;

        private List<Item> items = new ArrayList<>();

        private long subtotalPaise;
        private long deliveryChargePaise;
        private long totalPaise;

        private String currency = "INR";
        private String paymentMode = "DEMO_ONLY";
        private String paymentStatus = "DEMO_PAID";
        private String orderStatus = "CONFIRMED";

        private Instant createdAt;
        private Instant updatedAt;

        public MarketplaceGuestOrder() {
        }

        public String getId() { return id; }
        public void setId(String value) { this.id = value; }

        public String getOrderNumber() { return orderNumber; }
        public void setOrderNumber(String value) { this.orderNumber = value; }

        public String getCheckoutRequestId() { return checkoutRequestId; }
        public void setCheckoutRequestId(String value) { this.checkoutRequestId = value; }

        public String getCustomerName() { return customerName; }
        public void setCustomerName(String value) { this.customerName = value; }

        public String getCustomerEmail() { return customerEmail; }
        public void setCustomerEmail(String value) { this.customerEmail = value; }

        public String getPhone() { return phone; }
        public void setPhone(String value) { this.phone = value; }

        public String getAddress() { return address; }
        public void setAddress(String value) { this.address = value; }

        public List<Item> getItems() { return items; }
        public void setItems(List<Item> value) { this.items = value; }

        public long getSubtotalPaise() { return subtotalPaise; }
        public void setSubtotalPaise(long value) { this.subtotalPaise = value; }

        public long getDeliveryChargePaise() { return deliveryChargePaise; }
        public void setDeliveryChargePaise(long value) { this.deliveryChargePaise = value; }

        public long getTotalPaise() { return totalPaise; }
        public void setTotalPaise(long value) { this.totalPaise = value; }

        public String getCurrency() { return currency; }
        public void setCurrency(String value) { this.currency = value; }

        public String getPaymentMode() { return paymentMode; }
        public void setPaymentMode(String value) { this.paymentMode = value; }

        public String getPaymentStatus() { return paymentStatus; }
        public void setPaymentStatus(String value) { this.paymentStatus = value; }

        public String getOrderStatus() { return orderStatus; }
        public void setOrderStatus(String value) { this.orderStatus = value; }

        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant value) { this.createdAt = value; }

        public Instant getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(Instant value) { this.updatedAt = value; }

        public static class Item {

            private String productId;
            private String productName;
            private String brand;
            private String sellerName;
            private String category;
            private String unit;
            private String imageUrl;

            private long pricePaise;
            private int quantity;
            private long lineTotalPaise;

            public Item() {
            }

            public String getProductId() { return productId; }
            public void setProductId(String value) { this.productId = value; }

            public String getProductName() { return productName; }
            public void setProductName(String value) { this.productName = value; }

            public String getBrand() { return brand; }
            public void setBrand(String value) { this.brand = value; }

            public String getSellerName() { return sellerName; }
            public void setSellerName(String value) { this.sellerName = value; }

            public String getCategory() { return category; }
            public void setCategory(String value) { this.category = value; }

            public String getUnit() { return unit; }
            public void setUnit(String value) { this.unit = value; }

            public String getImageUrl() { return imageUrl; }
            public void setImageUrl(String value) { this.imageUrl = value; }

            public long getPricePaise() { return pricePaise; }
            public void setPricePaise(long value) { this.pricePaise = value; }

            public int getQuantity() { return quantity; }
            public void setQuantity(int value) { this.quantity = value; }

            public long getLineTotalPaise() { return lineTotalPaise; }
            public void setLineTotalPaise(long value) { this.lineTotalPaise = value; }
        }
    }

    public static class GuestCheckoutRequest {

        private String checkoutRequestId;
        private String customerName;
        private String customerEmail;
        private String phone;
        private String address;
        private List<GuestCheckoutItem> items;

        public GuestCheckoutRequest() {
        }

        public String getCheckoutRequestId() { return checkoutRequestId; }
        public void setCheckoutRequestId(String value) { this.checkoutRequestId = value; }

        public String getCustomerName() { return customerName; }
        public void setCustomerName(String value) { this.customerName = value; }

        public String getCustomerEmail() { return customerEmail; }
        public void setCustomerEmail(String value) { this.customerEmail = value; }

        public String getPhone() { return phone; }
        public void setPhone(String value) { this.phone = value; }

        public String getAddress() { return address; }
        public void setAddress(String value) { this.address = value; }

        public List<GuestCheckoutItem> getItems() { return items; }
        public void setItems(List<GuestCheckoutItem> value) { this.items = value; }
    }

    public static class GuestCheckoutItem {

        private String productId;
        private int quantity;

        public GuestCheckoutItem() {
        }

        public String getProductId() { return productId; }
        public void setProductId(String value) { this.productId = value; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int value) { this.quantity = value; }
    }
}
