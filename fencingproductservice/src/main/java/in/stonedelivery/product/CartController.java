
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
