
package in.stonedelivery.product;

import java.time.LocalDateTime;
import java.util.ArrayList;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sellers/{sellerId}/products")
public class SellerProductController {

    private final SellerRepository sellerRepository;
    private final ProductRepository productRepository;

    public SellerProductController(
            SellerRepository sellerRepository,
            ProductRepository productRepository) {

        this.sellerRepository = sellerRepository;
        this.productRepository = productRepository;
    }

    // ---------------------------------------------------------
    // ADD PRODUCT
    // ---------------------------------------------------------

    @PostMapping
    public ResponseEntity<?> addProduct(
            @PathVariable String sellerId,
            @RequestBody Product product,
            Authentication authentication) {

        Seller seller = getAuthenticatedSeller(
                sellerId, authentication);

        if (seller == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Seller account is not authorized.");
        }

        if (product == null) {
            return ResponseEntity.badRequest()
                    .body("Product information is required.");
        }

        if (isBlank(product.getName())) {
            return ResponseEntity.badRequest()
                    .body("Product name is required.");
        }

        if (isBlank(product.getDescription())) {
            return ResponseEntity.badRequest()
                    .body("Product description is required.");
        }

        if (isBlank(product.getCategory())) {
            return ResponseEntity.badRequest()
                    .body("Product category is required.");
        }

        if (isBlank(product.getSize())) {
            return ResponseEntity.badRequest()
                    .body("Product size is required.");
        }

        if (product.getPrice() < 0
                || product.getMrp() < 0
                || product.getStock() < 0) {

            return ResponseEntity.badRequest()
                    .body("Price, MRP and stock cannot be negative.");
        }

        if (product.getMrp() > 0
                && product.getPrice() > product.getMrp()) {

            return ResponseEntity.badRequest()
                    .body("Selling price cannot be greater than MRP.");
        }

        if (product.getMinimumOrder() < 1) {
            product.setMinimumOrder(1);
        }

        // Seller identity must come from the authenticated account.
        product.setId(null);
        product.setSellerId(sellerId);

        product.setSellerName(
                !isBlank(seller.getBusinessName())
                        ? seller.getBusinessName()
                        : seller.getName());

        product.setSellerType(seller.getSellerType());

        // New seller listings start as active catalogue records.
        product.setActive(true);

        if (product.getImages() == null) {
            product.setImages(new ArrayList<>());
        }

        LocalDateTime now = LocalDateTime.now();

        product.setCreatedAt(now);
        product.setUpdatedAt(now);

        Product savedProduct = productRepository.save(product);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedProduct);
    }

    // ---------------------------------------------------------
    // UPDATE PRODUCT
    // ---------------------------------------------------------

    @PutMapping("/{productId}")
    public ResponseEntity<?> updateProduct(
            @PathVariable String sellerId,
            @PathVariable String productId,
            @Valid @RequestBody SellerProductUpdateRequest request,
            Authentication authentication) {

        Seller seller = getAuthenticatedSeller(
                sellerId, authentication);

        if (seller == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Seller account is not authorized.");
        }

        if (request == null) {
            return ResponseEntity.badRequest()
                    .body("Product information is required.");
        }

        Product existingProduct = productRepository
                .findById(productId)
                .orElse(null);

        if (existingProduct == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Product not found.");
        }

        if (!sellerId.equals(existingProduct.getSellerId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Seller does not own this product.");
        }

        if (request.getPrice() == null || request.getPrice() < 0) {
            return ResponseEntity.badRequest()
                    .body("Product price cannot be negative.");
        }

        if (request.getMrp() == null || request.getMrp() < 0) {
            return ResponseEntity.badRequest()
                    .body("MRP cannot be negative.");
        }

        if (request.getMrp() > 0
                && request.getPrice() > request.getMrp()) {

            return ResponseEntity.badRequest()
                    .body("Selling price cannot be greater than MRP.");
        }

        if (request.getStock() < 0) {
            return ResponseEntity.badRequest()
                    .body("Stock cannot be negative.");
        }

        if (request.getMinimumOrder() < 1) {
            return ResponseEntity.badRequest()
                    .body("Minimum order must be at least 1.");
        }

        if (isBlank(request.getName())) {
            return ResponseEntity.badRequest()
                    .body("Product name is required.");
        }

        if (isBlank(request.getDescription())) {
            return ResponseEntity.badRequest()
                    .body("Product description is required.");
        }

        if (isBlank(request.getSize())) {
            return ResponseEntity.badRequest()
                    .body("Product size is required.");
        }

        // Product identity and seller ownership are not editable.
        existingProduct.setName(request.getName().trim());
        existingProduct.setDescription(request.getDescription().trim());
        existingProduct.setSize(request.getSize());

        existingProduct.setBrand(request.getBrand());
        existingProduct.setSku(request.getSku());
        existingProduct.setManufacturer(request.getManufacturer());
        existingProduct.setModelNumber(request.getModelNumber());

        existingProduct.setColor(request.getColor());
        existingProduct.setMaterial(request.getMaterial());
        existingProduct.setWeight(request.getWeight());
        existingProduct.setDimensions(request.getDimensions());

        existingProduct.setCondition(request.getCondition());
        existingProduct.setWarranty(request.getWarranty());
        existingProduct.setCountryOfOrigin(
                request.getCountryOfOrigin());

        existingProduct.setBulletPoints(request.getBulletPoints());
        existingProduct.setSearchKeywords(request.getSearchKeywords());

        existingProduct.setPrice(request.getPrice());
        existingProduct.setMrp(request.getMrp());

        existingProduct.setCategory(request.getCategory());
        existingProduct.setSubcategory(request.getSubcategory());
        existingProduct.setProductType(request.getProductType());
        existingProduct.setUnit(request.getUnit());

        existingProduct.setMinimumOrder(request.getMinimumOrder());
        existingProduct.setStock(request.getStock());

        // Only replace photos when the request supplies a non-empty list.
        // An ordinary product update must not erase uploaded photos.
        if (request.getImages() != null
                && !request.getImages().isEmpty()) {

            existingProduct.setImages(request.getImages());
        }

        existingProduct.setLocation(request.getLocation());
        existingProduct.setCity(request.getCity());
        existingProduct.setState(request.getState());

        existingProduct.setLatitude(request.getLatitude());
        existingProduct.setLongitude(request.getLongitude());

        existingProduct.setSpecifications(
                request.getSpecifications());

        existingProduct.setEstimatedDeliveryMinutes(
                request.getEstimatedDeliveryMinutes());

        existingProduct.setDeliveryArea(
                request.getDeliveryArea());

        existingProduct.setUpdatedAt(LocalDateTime.now());

        Product updatedProduct =
                productRepository.save(existingProduct);

        return ResponseEntity.ok(updatedProduct);
    }

    // ---------------------------------------------------------
    // DELETE PRODUCT
    // ---------------------------------------------------------

    @DeleteMapping("/{productId}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable String sellerId,
            @PathVariable String productId,
            Authentication authentication) {

        Seller seller = getAuthenticatedSeller(
                sellerId, authentication);

        if (seller == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Seller account is not authorized.");
        }

        Product product = productRepository.findById(productId)
                .orElse(null);

        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Product not found.");
        }

        if (!sellerId.equals(product.getSellerId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Seller does not own this product.");
        }

        // Soft delete: retain the database record and order history.
        product.setActive(false);
        product.setUpdatedAt(LocalDateTime.now());

        productRepository.save(product);

        return ResponseEntity.noContent().build();
    }

    // ---------------------------------------------------------
    // SELLER AUTHORIZATION
    // ---------------------------------------------------------

    private Seller getAuthenticatedSeller(
            String sellerId,
            Authentication authentication) {

        if (authentication == null
                || isBlank(authentication.getName())) {
            return null;
        }

        Seller seller = sellerRepository.findById(sellerId)
                .orElse(null);

        if (seller == null) {
            return null;
        }

        String loginEmail = authentication.getName()
                .trim()
                .toLowerCase();

        String sellerEmail = seller.getEmail();

        if (isBlank(sellerEmail)
                || !loginEmail.equals(
                        sellerEmail.trim().toLowerCase())
                || !seller.isActive()) {

            return null;
        }

        return seller;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
