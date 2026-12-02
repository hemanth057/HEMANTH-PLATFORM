package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/grocery")
public class GroceryDemoCheckoutController {

    private static final String GROCERY_CATEGORY = "Grocery & Daily Needs";

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final CustomerAddressRepository addressRepository;
    private final GroceryOrderRepository orderRepository;
    private final MarketplaceDeliveryOrderRepository deliveryOrderRepository;
    private final MarketplaceSellerFulfilmentService sellerFulfilmentService;
    private final MongoTemplate mongoTemplate;

    public GroceryDemoCheckoutController(
            CartRepository cartRepository,
            ProductRepository productRepository,
            CustomerAddressRepository addressRepository,
            GroceryOrderRepository orderRepository,
            MarketplaceDeliveryOrderRepository deliveryOrderRepository,
            MarketplaceSellerFulfilmentService sellerFulfilmentService,
            MongoTemplate mongoTemplate) {

        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.addressRepository = addressRepository;
        this.orderRepository = orderRepository;
        this.deliveryOrderRepository = deliveryOrderRepository;
        this.sellerFulfilmentService = sellerFulfilmentService;
        this.mongoTemplate = mongoTemplate;
    }

    @PostMapping("/checkout/demo/complete")
    public ResponseEntity<?> completeDemoCheckout(
            Authentication authentication,
            @RequestHeader(value = "Idempotency-Key", required = false)
            String checkoutRequestId,
            @RequestBody CompleteRequest request) {

        String email = getCustomerEmail(authentication);

        if (email == null) {
            return error(HttpStatus.UNAUTHORIZED,
                    "Please log in before checkout.");
        }

        if (isBlank(checkoutRequestId) || checkoutRequestId.length() > 100) {
            return error(HttpStatus.BAD_REQUEST,
                    "A valid Idempotency-Key is required.");
        }

        checkoutRequestId = checkoutRequestId.trim();

        if (request == null || isBlank(request.getAddressId())) {
            return error(HttpStatus.BAD_REQUEST,
                    "Please select a delivery address.");
        }

        GroceryOrder existingOrder =
                orderRepository.findByCustomerEmailAndCheckoutRequestId(
                        email, checkoutRequestId).orElse(null);

        if (existingOrder != null) {
            createGroceryDeliveryIfMissing(existingOrder);
            clearCustomerCart(email);
            return ResponseEntity.ok(existingOrder);
        }

        CustomerAddress customerAddress =
                addressRepository.findByAddressIdAndCustomerEmailAndActiveTrue(
                        request.getAddressId().trim(), email).orElse(null);

        if (customerAddress == null) {
            return error(HttpStatus.NOT_FOUND,
                    "Selected delivery address was not found.");
        }

        Cart cart = cartRepository.findByUserId(email).orElse(null);

        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            return error(HttpStatus.BAD_REQUEST,
                    "Your Grocery cart is empty.");
        }

        List<GroceryOrder.Item> orderItems = new ArrayList<>();
        List<StockChange> stockChanges = new ArrayList<>();
        long subtotalPaise = 0;

        try {
            for (Cart.CartItem cartItem : cart.getItems()) {
                if (cartItem == null) {
                    return error(HttpStatus.BAD_REQUEST, "Invalid cart item.");
                }

                String itemType = cartItem.getItemType();

                if (itemType != null && !"PRODUCT".equalsIgnoreCase(itemType)) {
                    return error(HttpStatus.BAD_REQUEST,
                            "Your cart contains a non-product item. "
                                    + "Please use the correct checkout.");
                }

                String productId = cartItem.getProductId();
                int quantity = cartItem.getQuantity();

                if (isBlank(productId) || quantity <= 0) {
                    return error(HttpStatus.BAD_REQUEST,
                            "Invalid Grocery product or quantity.");
                }

                Product product = productRepository.findById(productId).orElse(null);

                if (product == null || !product.isActive()) {
                    return error(HttpStatus.NOT_FOUND,
                            "A Grocery product is unavailable.");
                }

                if (product.getCategory() == null
                        || !GROCERY_CATEGORY.equalsIgnoreCase(
                                product.getCategory().trim())) {
                    return error(HttpStatus.BAD_REQUEST,
                            "Only Grocery products can be purchased "
                                    + "through Grocery checkout.");
                }

                if (quantity < Math.max(1, product.getMinimumOrder())) {
                    return error(HttpStatus.BAD_REQUEST,
                            "Quantity is below the minimum order for "
                                    + product.getName());
                }

                if (quantity > product.getStock()) {
                    return error(HttpStatus.CONFLICT,
                            "Insufficient stock for " + product.getName());
                }

                long unitPricePaise = product.getPricePaise();

                if (unitPricePaise < 0) {
                    return error(HttpStatus.BAD_REQUEST, "Invalid product price.");
                }

                long lineTotalPaise =
                        Math.multiplyExact(unitPricePaise, (long) quantity);

                subtotalPaise = Math.addExact(subtotalPaise, lineTotalPaise);

                GroceryOrder.Item orderItem = new GroceryOrder.Item();
                orderItem.setProductId(product.getId());
                orderItem.setProductName(product.getName());
                orderItem.setUnit(product.getUnit());
                orderItem.setPricePaise(unitPricePaise);
                orderItem.setQuantity(quantity);
                orderItem.setLineTotalPaise(lineTotalPaise);

                if (product.getImages() != null && !product.getImages().isEmpty()) {
                    orderItem.setImageUrl(product.getImages().get(0));
                }

                orderItems.add(orderItem);
            }
        } catch (ArithmeticException ex) {
            return error(HttpStatus.BAD_REQUEST,
                    "Order amount exceeds the permitted limit.");
        }

        if (orderItems.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST,
                    "No valid Grocery products were found.");
        }

        GroceryOrder.Address address = new GroceryOrder.Address();
        address.setReceiverName(customerAddress.getReceiverName());
        address.setMobile(customerAddress.getMobile());
        address.setHouse(customerAddress.getHouse());
        address.setStreet(customerAddress.getStreet());
        address.setVillage(customerAddress.getVillage());
        address.setCity(customerAddress.getCity());
        address.setState(customerAddress.getState());
        address.setPincode(customerAddress.getPincode());

        // Decrease stock atomically for each order item.
        for (GroceryOrder.Item item : orderItems) {
            Query stockQuery = Query.query(
                    Criteria.where("id").is(item.getProductId())
                            .and("active").is(true)
                            .and("stock").gte(item.getQuantity()));

            Update stockUpdate = new Update().inc("stock", -item.getQuantity());

            Product updatedProduct = mongoTemplate.findAndModify(
                    stockQuery,
                    stockUpdate,
                    FindAndModifyOptions.options().returnNew(true),
                    Product.class);

            if (updatedProduct == null) {
                rollbackStock(stockChanges);
                return error(HttpStatus.CONFLICT,
                        "Stock changed during checkout for "
                                + item.getProductName()
                                + ". Please refresh your cart.");
            }

            stockChanges.add(new StockChange(
                    item.getProductId(), item.getQuantity()));
        }

        Instant now = Instant.now();

        GroceryOrder order = new GroceryOrder();
        order.setOrderNumber(
                "GRO-" + UUID.randomUUID().toString()
                        .replace("-", "").substring(0, 12).toUpperCase());
        order.setCheckoutRequestId(checkoutRequestId);
        order.setCustomerEmail(email);
        order.setItems(orderItems);
        order.setDeliveryAddress(address);
        order.setSubtotalPaise(subtotalPaise);
        order.setDeliveryChargePaise(0);
        order.setTotalPaise(subtotalPaise);
        order.setCurrency("INR");
        order.setPaymentMode("DEMO_ONLY");
        order.setPaymentStatus("DEMO_PAID");
        order.setOrderStatus("CONFIRMED");
        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        GroceryOrder savedOrder;

        try {
            savedOrder = orderRepository.save(order);
        } catch (DuplicateKeyException ex) {
            rollbackStock(stockChanges);

            GroceryOrder duplicate =
                    orderRepository.findByCustomerEmailAndCheckoutRequestId(
                            email, checkoutRequestId).orElse(null);

            if (duplicate != null) {
                createGroceryDeliveryIfMissing(duplicate);
                clearCustomerCart(email);
                return ResponseEntity.ok(duplicate);
            }

            return error(HttpStatus.CONFLICT,
                    "This checkout request has already been processed.");
        } catch (RuntimeException ex) {
            rollbackStock(stockChanges);
            return error(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to save Grocery order. "
                            + "Please retry with the same checkout request ID.");
        }

        // Create the matching Local Delivery record after the Grocery order is saved.
        createGroceryDeliveryIfMissing(savedOrder);

        try {
            clearCustomerCart(email);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.CREATED).body(savedOrder);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(savedOrder);
    }

    /**
     * Creates a Local Delivery order for a Grocery order, unless one already exists.
     */
    private void createGroceryDeliveryIfMissing(GroceryOrder groceryOrder) {
        if (groceryOrder == null || isBlank(groceryOrder.getOrderNumber())) {
            return;
        }

        MarketplaceDeliveryOrder existingDelivery =
                deliveryOrderRepository.findByOrderId(
                        groceryOrder.getOrderNumber()).orElse(null);

        // Avoid duplicate delivery records on checkout retries.
        if (existingDelivery != null) {
            return;
        }

        MarketplaceDeliveryOrder delivery = new MarketplaceDeliveryOrder();

        delivery.setOrderId(groceryOrder.getOrderNumber());
        delivery.setServiceType("GROCERY");
        delivery.setCustomerId(groceryOrder.getCustomerEmail());
        delivery.setCustomerName(groceryOrder.getCustomerEmail());

        GroceryOrder.Address address = groceryOrder.getDeliveryAddress();

        if (address != null) {
            if (!isBlank(address.getReceiverName())) {
                delivery.setCustomerName(address.getReceiverName());
            }

            delivery.setPhone(address.getMobile());
            delivery.setDeliveryAddress(formatGroceryAddress(address));
        }

        // GroceryOrder currently does not contain the store's actual pickup address.
        delivery.setPickupAddress("Grocery store");
        delivery.setStatus("REQUESTED");

        Instant now = Instant.now();

        delivery.setCreatedAt(
                groceryOrder.getCreatedAt() == null
                        ? now
                        : groceryOrder.getCreatedAt());

        delivery.setUpdatedAt(now);

        List<MarketplaceDeliveryOrder.Item> deliveryItems = new ArrayList<>();

        if (groceryOrder.getItems() != null) {
            for (GroceryOrder.Item item : groceryOrder.getItems()) {
                if (item != null) {
                    deliveryItems.add(
                            new MarketplaceDeliveryOrder.Item(
                                    item.getProductName(),
                                    item.getQuantity()));
                }
            }
        }

        delivery.setItems(deliveryItems);

        List<String> productIds = new ArrayList<>();
        if (groceryOrder.getItems() != null) {
            for (GroceryOrder.Item item : groceryOrder.getItems()) {
                if (item != null && !isBlank(item.getProductId())) {
                    productIds.add(item.getProductId());
                }
            }
        }
        sellerFulfilmentService.attachSellerPickups(delivery, productIds);
        deliveryOrderRepository.save(delivery);
    }

    private String formatGroceryAddress(GroceryOrder.Address address) {
        List<String> parts = new ArrayList<>();

        addAddressPart(parts, address.getHouse());
        addAddressPart(parts, address.getStreet());
        addAddressPart(parts, address.getVillage());
        addAddressPart(parts, address.getCity());
        addAddressPart(parts, address.getState());
        addAddressPart(parts, address.getPincode());

        return String.join(", ", parts);
    }

    private void addAddressPart(List<String> parts, String value) {
        if (!isBlank(value)) {
            parts.add(value.trim());
        }
    }

    @GetMapping("/orders")
    public ResponseEntity<?> getMyOrders(Authentication authentication) {
        String email = getCustomerEmail(authentication);

        if (email == null) {
            return error(HttpStatus.UNAUTHORIZED, "Please log in first.");
        }

        return ResponseEntity.ok(
                orderRepository.findByCustomerEmailOrderByCreatedAtDesc(email));
    }

    @GetMapping("/orders/{orderNumber}")
    public ResponseEntity<?> getOrderDetails(
            Authentication authentication,
            @PathVariable String orderNumber) {

        String email = getCustomerEmail(authentication);

        if (email == null) {
            return error(HttpStatus.UNAUTHORIZED, "Please log in first.");
        }

        GroceryOrder order =
                orderRepository.findByOrderNumberAndCustomerEmail(
                        orderNumber, email).orElse(null);

        if (order == null) {
            return error(HttpStatus.NOT_FOUND, "Grocery order was not found.");
        }

        return ResponseEntity.ok(order);
    }

    private void clearCustomerCart(String email) {
        Cart cart = cartRepository.findByUserId(email).orElse(null);

        if (cart == null) {
            return;
        }

        if (cart.getItems() != null) {
            cart.getItems().clear();
        }

        cart.setTotalPaise(0);
        cartRepository.save(cart);
    }

    private void rollbackStock(List<StockChange> changes) {
        for (StockChange change : changes) {
            Query query = Query.query(
                    Criteria.where("id").is(change.productId));

            Update update = new Update().inc("stock", change.quantity);

            mongoTemplate.updateFirst(query, update, Product.class);
        }
    }

    private String getCustomerEmail(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().trim().isEmpty()) {
            return null;
        }

        return authentication.getName().trim().toLowerCase();
    }

    private ResponseEntity<?> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static class CompleteRequest {
        private String addressId;

        public CompleteRequest() {
        }

        public String getAddressId() {
            return addressId;
        }

        public void setAddressId(String addressId) {
            this.addressId = addressId;
        }
    }

    private static class StockChange {
        private final String productId;
        private final int quantity;

        private StockChange(String productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }
}