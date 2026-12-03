
package in.stonedelivery.product;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository repository;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    // PUBLIC PRODUCT CATALOGUE

    @Cacheable(cacheNames = "activeProducts", key = "'all'")
    @GetMapping
    public List<Product> getAllProducts() {
        return repository.findByActiveTrue();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(
            @PathVariable String id) {

        return repository.findById(id)
                .filter(Product::isActive)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .build());
    }

    // CATEGORY BROWSING

    @GetMapping("/category/{category}")
    public ResponseEntity<?> getProductsByCategory(
            @PathVariable String category,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "0") int page,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "30") int size) {

        if (page < 0 || page > 10000 || size < 1 || size > 50) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Page must be 0-10000 and size must be 1-50.");
        }

        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(
                        page, size,
                        org.springframework.data.domain.Sort.by(
                                org.springframework.data.domain.Sort.Direction.DESC,
                                "featured"));

        org.springframework.data.domain.Page<Product> result =
                repository.findByActiveTrueAndCategoryIgnoreCase(category, pageable);

        // Maintain compatibility with clients that expected a bare list.
        if (page == 0 && !org.springframework.util.StringUtils.hasText(
                org.springframework.web.context.request.RequestContextHolder
                        .getRequestAttributes() instanceof org.springframework.web.context.request.ServletRequestAttributes attrs
                        ? attrs.getRequest().getParameter("size") : null)) {
            return ResponseEntity.ok(result.getContent());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/category/{category}/{subcategory}")
    public org.springframework.data.domain.Page<Product> getProductsByCategoryAndSubcategory(
            @PathVariable String category,
            @PathVariable String subcategory,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "0") int page,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "30") int size) {

        if (page < 0 || page > 10000 || size < 1 || size > 50) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Page must be 0-10000 and size must be 1-50.");
        }

        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(
                        page, size,
                        org.springframework.data.domain.Sort.by(
                                org.springframework.data.domain.Sort.Direction.DESC,
                                "featured"));

        return repository.findByActiveTrueAndCategoryIgnoreCaseAndSubcategoryIgnoreCase(
                category, subcategory, pageable);
    }

    // PRODUCT TYPE

    @GetMapping("/type/{productType}")
    public List<Product> getProductsByProductType(
            @PathVariable String productType) {

        return repository.findByProductTypeAndActiveTrue(productType);
    }

    // FEATURED PRODUCTS

    @GetMapping("/featured")
    public List<Product> getFeaturedProducts() {
        return repository.findByFeaturedTrueAndActiveTrue();
    }

    // SELLER PRODUCTS

    @GetMapping("/seller/{sellerId}")
    public List<Product> getProductsBySeller(
            @PathVariable String sellerId) {

        return repository.findBySellerIdAndActiveTrue(sellerId);
    }

    // CITY PRODUCTS

    @GetMapping("/city/{city}")
    public List<Product> getProductsByCity(
            @PathVariable String city) {

        return repository.findByCityAndActiveTrue(city);
    }

    // DELIVERY AVAILABLE

    @GetMapping("/delivery")
    public List<Product> getDeliveryAvailableProducts() {
        return repository.findByDeliveryAvailableTrueAndActiveTrue();
    }

    // ADMIN - CREATE

    @CacheEvict(cacheNames = "activeProducts", allEntries = true)
    @PostMapping
    public ResponseEntity<Product> createProduct(
            @Valid @RequestBody Product product) {

        product.setId(null);
        product.setActive(true);

        LocalDateTime now = LocalDateTime.now();

        if (product.getCreatedAt() == null) {
            product.setCreatedAt(now);
        }

        product.setUpdatedAt(now);

        Product saved = repository.save(product);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(saved);
    }

    // ADMIN - UPDATE

    @CacheEvict(cacheNames = "activeProducts", allEntries = true)
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable String id,
            @Valid @RequestBody Product request) {

        Product existing = repository.findById(id).orElse(null);

        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        existing.setName(request.getName());
        existing.setDescription(request.getDescription());
        existing.setSize(request.getSize());

        existing.setBrand(request.getBrand());
        existing.setSku(request.getSku());
        existing.setManufacturer(request.getManufacturer());
        existing.setModelNumber(request.getModelNumber());
        existing.setColor(request.getColor());
        existing.setMaterial(request.getMaterial());
        existing.setWeight(request.getWeight());
        existing.setDimensions(request.getDimensions());
        existing.setCondition(request.getCondition());
        existing.setWarranty(request.getWarranty());
        existing.setCountryOfOrigin(request.getCountryOfOrigin());

        existing.setBulletPoints(request.getBulletPoints());
        existing.setSearchKeywords(request.getSearchKeywords());

        existing.setPrice(request.getPrice());
        existing.setMrp(request.getMrp());

        existing.setCategory(request.getCategory());
        existing.setSubcategory(request.getSubcategory());
        existing.setProductType(request.getProductType());
        existing.setUnit(request.getUnit());

        existing.setMinimumOrder(request.getMinimumOrder());
        existing.setStock(request.getStock());
        existing.setActive(request.isActive());
        existing.setFeatured(request.isFeatured());

        existing.setDeliveryAvailable(
                request.isDeliveryAvailable());

        existing.setImages(request.getImages());

        existing.setSellerId(request.getSellerId());
        existing.setSellerName(request.getSellerName());
        existing.setSellerType(request.getSellerType());

        existing.setLocation(request.getLocation());
        existing.setCity(request.getCity());
        existing.setState(request.getState());
        existing.setLatitude(request.getLatitude());
        existing.setLongitude(request.getLongitude());

        existing.setSpecifications(request.getSpecifications());

        existing.setEstimatedDeliveryMinutes(
                request.getEstimatedDeliveryMinutes());

        existing.setDeliveryArea(request.getDeliveryArea());

        LocalDateTime now = LocalDateTime.now();

        existing.setUpdatedAt(now);

        if (existing.getCreatedAt() == null) {
            existing.setCreatedAt(now);
        }

        Product saved = repository.save(existing);

        return ResponseEntity.ok(saved);
    }

    // ADMIN - DEACTIVATE

    @CacheEvict(cacheNames = "activeProducts", allEntries = true)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateProduct(
            @PathVariable String id) {

        Product existing = repository.findById(id).orElse(null);

        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        existing.setActive(false);
        existing.setUpdatedAt(LocalDateTime.now());

        repository.save(existing);

        return ResponseEntity.noContent().build();
    }
}
