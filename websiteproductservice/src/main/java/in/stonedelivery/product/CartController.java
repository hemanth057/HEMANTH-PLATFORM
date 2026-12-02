
package in.stonedelivery.product;

import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartController(
            CartRepository cartRepository,
            ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public ResponseEntity<?> getMyCart(Authentication authentication) {

        String customerEmail = getCustomerEmail(authentication);

        if (customerEmail == null) {
            return unauthorized();
        }

        Cart cart = getOrCreateCart(customerEmail);
        return ResponseEntity.ok(cart);
    }

    @PostMapping("/{productId}")
    public ResponseEntity<?> addToCart(
            Authentication authentication,
            @PathVariable String productId,
            @RequestBody QuantityRequest request) {

        String customerEmail = getCustomerEmail(authentication);

        if (customerEmail == null) {
            return unauthorized();
        }

        if (productId == null || productId.trim().isEmpty()
                || request == null || request.getQuantity() <= 0) {
            return ResponseEntity.badRequest().body(
                    Map.of("message",
                            "Product ID and a positive quantity are required."));
        }

        productId = productId.trim();

        Product product = productRepository.findById(productId)
                .orElse(null);

        if (product == null || !product.isActive()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", "Product not found or inactive."));
        }

        Cart cart = getOrCreateCart(customerEmail);

        if (cart.getItems() == null) {
            cart.setItems(new ArrayList<>());
        }

        Cart.CartItem existingItem = null;

        for (Cart.CartItem item : cart.getItems()) {
            if (productId.equals(item.getProductId())) {
                existingItem = item;
                break;
            }
        }

        int newQuantity = request.getQuantity();

        if (existingItem != null) {
            newQuantity += existingItem.getQuantity();
        }

        if (newQuantity > product.getStock()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of(
                            "message",
                            "Requested quantity exceeds available stock.",
                            "availableStock",
                            product.getStock()));
        }

        if (existingItem != null) {
            existingItem.setQuantity(newQuantity);
            existingItem.setPricePaise(product.getPricePaise());
        } else {
            Cart.CartItem item = new Cart.CartItem();
            item.setItemType("PRODUCT");
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setPricePaise(product.getPricePaise());
            item.setQuantity(request.getQuantity());

            if (product.getImages() != null
                    && !product.getImages().isEmpty()) {
                item.setImageUrl(product.getImages().get(0));
            }

            cart.getItems().add(item);
        }

        calculateTotal(cart);

        return ResponseEntity.ok(cartRepository.save(cart));
    }

    /**
     * Merge a signed-in customer's guest cart into the server cart.
     * Quantities are additional; product metadata and prices come from the catalogue.
     * mergeRequestId makes a retry safe after a lost response.
     */
    @PostMapping("/merge")
    public ResponseEntity<?> mergeGuestCart(
            Authentication authentication,
            @RequestBody(required = false) MergeCartRequest request) {
        String customerEmail = getCustomerEmail(authentication);
        if (customerEmail == null) return unauthorized();

        if (request == null || request.getItems() == null
                || request.getItems().isEmpty() || request.getItems().size() > 50
                || request.getMergeRequestId() == null
                || request.getMergeRequestId().trim().isEmpty()
                || request.getMergeRequestId().trim().length() > 100) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "A valid merge request and guest cart items are required."));
        }

        String marker = "GUEST_CART_MERGE:" + request.getMergeRequestId().trim();
        // Serialize concurrent merge attempts per authenticated cart.
        synchronized (("cart-merge:" + customerEmail).intern()) {
            Cart cart = getOrCreateCart(customerEmail);
            if (cart.getAppliedCartMerges() != null
                    && cart.getAppliedCartMerges().contains(marker)) {
                return ResponseEntity.ok(cart);
            }

            Map<String, Integer> guestQuantities = new java.util.LinkedHashMap<>();
            for (MergeCartItem requested : request.getItems()) {
                if (requested == null || requested.getProductId() == null
                        || requested.getProductId().trim().isEmpty()
                        || requested.getQuantity() <= 0 || requested.getQuantity() > 20) {
                    return ResponseEntity.badRequest().body(
                            Map.of("message", "Each guest item needs a product ID and quantity from 1 to 20."));
                }
                String id = requested.getProductId().trim();
                guestQuantities.merge(id, requested.getQuantity(), Integer::sum);
                if (guestQuantities.get(id) > 20) {
                    return ResponseEntity.badRequest().body(
                            Map.of("message", "Guest quantity for a product cannot exceed 20."));
                }
            }

            Map<String, Product> products = new java.util.LinkedHashMap<>();
            Map<String, Integer> mergedQuantities = new java.util.LinkedHashMap<>();
            for (Map.Entry<String, Integer> entry : guestQuantities.entrySet()) {
                Product product = productRepository.findById(entry.getKey()).orElse(null);
                if (product == null || !product.isActive()) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                            Map.of("message", "A product in your guest cart is unavailable."));
                }

                Cart.CartItem existing = null;
                for (Cart.CartItem item : cart.getItems()) {
                    if ("PRODUCT".equalsIgnoreCase(item.getItemType())
                            && entry.getKey().equals(item.getProductId())) {
                        existing = item;
                        break;
                    }
                }
                int quantity = entry.getValue() + (existing == null ? 0 : existing.getQuantity());
                if (quantity <= 0 || quantity > product.getStock()) {
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(
                            Map.of("message", "Merged quantity exceeds available stock for " + product.getName() + ".",
                                    "availableStock", product.getStock(),
                                    "requestedQuantity", quantity));
                }
                products.put(entry.getKey(), product);
                mergedQuantities.put(entry.getKey(), quantity);
            }

            // Build and persist a complete replacement only after every product validates.
            java.util.List<Cart.CartItem> mergedItems = new ArrayList<>(
                    cart.getItems() == null ? java.util.List.of() : cart.getItems());
            for (Map.Entry<String, Integer> entry : mergedQuantities.entrySet()) {
                Product product = products.get(entry.getKey());
                Cart.CartItem target = null;
                for (Cart.CartItem item : mergedItems) {
                    if ("PRODUCT".equalsIgnoreCase(item.getItemType())
                            && entry.getKey().equals(item.getProductId())) {
                        target = item;
                        break;
                    }
                }
                if (target == null) {
                    target = new Cart.CartItem();
                    target.setItemType("PRODUCT");
                    target.setProductId(product.getId());
                    mergedItems.add(target);
                }
                target.setProductName(product.getName());
                target.setPricePaise(product.getPricePaise());
                target.setQuantity(entry.getValue());
                target.setImageUrl(product.getImages() != null && !product.getImages().isEmpty()
                        ? product.getImages().get(0) : null);
            }

            cart.setItems(mergedItems);
            if (cart.getAppliedCartMerges() == null) {
                cart.setAppliedCartMerges(new ArrayList<>());
            }
            cart.getAppliedCartMerges().add(marker);
            calculateTotal(cart);
            return ResponseEntity.ok(cartRepository.save(cart));
        }
    }

    public static class MergeCartRequest {
        private String mergeRequestId;
        private java.util.List<MergeCartItem> items;
        public MergeCartRequest() {}
        public String getMergeRequestId() { return mergeRequestId; }
        public void setMergeRequestId(String mergeRequestId) { this.mergeRequestId = mergeRequestId; }
        public java.util.List<MergeCartItem> getItems() { return items; }
        public void setItems(java.util.List<MergeCartItem> items) { this.items = items; }
    }

    public static class MergeCartItem {
        private String productId;
        private int quantity;
        public MergeCartItem() {}
        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
    }

    @PutMapping("/{productId}")
    public ResponseEntity<?> updateQuantity(
            Authentication authentication,
            @PathVariable String productId,
            @RequestBody QuantityRequest request) {

        String customerEmail = getCustomerEmail(authentication);

        if (customerEmail == null) {
            return unauthorized();
        }

        if (productId == null || productId.trim().isEmpty()
                || request == null || request.getQuantity() <= 0) {
            return ResponseEntity.badRequest().body(
                    Map.of("message",
                            "Product ID and a positive quantity are required."));
        }

        productId = productId.trim();

        Cart cart = cartRepository.findByUserId(customerEmail)
                .orElse(null);

        if (cart == null || cart.getItems() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", "Cart not found."));
        }

        Product product = productRepository.findById(productId)
                .orElse(null);

        if (product == null || !product.isActive()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", "Product not found or inactive."));
        }

        if (request.getQuantity() > product.getStock()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of(
                            "message",
                            "Requested quantity exceeds available stock.",
                            "availableStock",
                            product.getStock()));
        }

        Cart.CartItem targetItem = null;

        for (Cart.CartItem item : cart.getItems()) {
            if (productId.equals(item.getProductId())) {
                targetItem = item;
                break;
            }
        }

        if (targetItem == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", "Product is not in your cart."));
        }

        targetItem.setQuantity(request.getQuantity());
        targetItem.setPricePaise(product.getPricePaise());

        calculateTotal(cart);

        return ResponseEntity.ok(cartRepository.save(cart));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<?> removeFromCart(
            Authentication authentication,
            @PathVariable String productId) {

        String customerEmail = getCustomerEmail(authentication);

        if (customerEmail == null) {
            return unauthorized();
        }

        if (productId == null || productId.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Product ID is required."));
        }

        Cart cart = cartRepository.findByUserId(customerEmail)
                .orElse(null);

        if (cart == null || cart.getItems() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", "Cart not found."));
        }

        boolean removed = cart.getItems().removeIf(
                item -> "PRODUCT".equalsIgnoreCase(item.getItemType())
                        && productId.equals(item.getProductId()));

        if (!removed) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", "Product is not in your cart."));
        }

        calculateTotal(cart);

        return ResponseEntity.ok(cartRepository.save(cart));
    }

    @DeleteMapping
    public ResponseEntity<?> clearCart(Authentication authentication) {

        String customerEmail = getCustomerEmail(authentication);

        if (customerEmail == null) {
            return unauthorized();
        }

        Cart cart = cartRepository.findByUserId(customerEmail)
                .orElse(null);

        if (cart == null) {
            return ResponseEntity.noContent().build();
        }

        if (cart.getItems() == null) {
            cart.setItems(new ArrayList<>());
        } else {
            cart.getItems().clear();
        }

        cart.setTotalPaise(0);

        cartRepository.save(cart);

        return ResponseEntity.noContent().build();
    }

    private Cart getOrCreateCart(String customerEmail) {

        Optional<Cart> existingCart =
                cartRepository.findByUserId(customerEmail);

        if (existingCart.isPresent()) {
            Cart cart = existingCart.get();

            if (cart.getItems() == null) {
                cart.setItems(new ArrayList<>());
            }

            calculateTotal(cart);
            return cart;
        }

        Cart cart = new Cart();
        cart.setUserId(customerEmail);
        cart.setItems(new ArrayList<>());
        cart.setTotalPaise(0);

        return cartRepository.save(cart);
    }

    private String getCustomerEmail(Authentication authentication) {

        if (authentication == null
                || authentication.getName() == null
                || authentication.getName().trim().isEmpty()) {
            return null;
        }

        return authentication.getName().trim().toLowerCase();
    }

    private ResponseEntity<?> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("message", "Please log in to access your cart."));
    }

    private void calculateTotal(Cart cart) {

        long total = 0;

        if (cart.getItems() != null) {
            for (Cart.CartItem item : cart.getItems()) {
                if ("PRODUCT".equalsIgnoreCase(item.getItemType())) {
                    total += item.getPricePaise() * item.getQuantity();
                }
            }
        }

        cart.setTotalPaise(total);
    }

    public static class QuantityRequest {

        private int quantity;

        public QuantityRequest() {
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
    }
}
