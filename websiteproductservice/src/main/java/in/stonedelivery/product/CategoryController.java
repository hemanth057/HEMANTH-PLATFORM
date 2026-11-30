package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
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
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // =========================================================
    // PUBLIC APIs
    // =========================================================

    /**
     * Get all active marketplace categories.
     *
     * GET /api/categories
     */
    @GetMapping
    public ResponseEntity<List<Category>> getActiveCategories() {

        List<Category> categories =
                categoryRepository.findByActiveTrueOrderByDisplayOrderAsc();

        return ResponseEntity.ok(categories);
    }

    /**
     * Get featured categories.
     *
     * GET /api/categories/featured
     */
    @GetMapping("/featured")
    public ResponseEntity<List<Category>> getFeaturedCategories() {

        List<Category> categories =
                categoryRepository
                        .findByActiveTrueAndFeaturedTrueOrderByDisplayOrderAsc();

        return ResponseEntity.ok(categories);
    }

    /**
     * Get categories enabled for marketplace.
     *
     * GET /api/categories/marketplace
     */
    @GetMapping("/marketplace")
    public ResponseEntity<List<Category>> getMarketplaceCategories() {

        List<Category> categories =
                categoryRepository
                        .findByMarketplaceEnabledTrueAndActiveTrueOrderByDisplayOrderAsc();

        return ResponseEntity.ok(categories);
    }

    /**
     * Get category by slug.
     *
     * GET /api/categories/slug/{slug}
     */
    @GetMapping("/slug/{slug}")
    public ResponseEntity<?> getBySlug(
            @PathVariable String slug) {

        Optional<Category> optionalCategory =
                categoryRepository.findBySlugAndActiveTrue(slug);

        if (optionalCategory.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Category not found");
        }

        return ResponseEntity.ok(optionalCategory.get());
    }

    /**
     * Get subcategories by parent category ID.
     *
     * GET /api/categories/parent/{parentCategoryId}/subcategories
     */
    @GetMapping("/parent/{parentCategoryId}/subcategories")
    public ResponseEntity<List<Category>> getSubcategories(
            @PathVariable String parentCategoryId) {

        List<Category> categories =
                categoryRepository
                        .findByParentCategoryIdAndActiveTrueOrderByDisplayOrderAsc(
                                parentCategoryId);

        return ResponseEntity.ok(categories);
    }

    /**
     * Get one category by ID.
     *
     * GET /api/categories/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getCategory(
            @PathVariable String id) {

        Optional<Category> optionalCategory =
                categoryRepository.findById(id);

        if (optionalCategory.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Category not found");
        }

        return ResponseEntity.ok(optionalCategory.get());
    }

    // =========================================================
    // ADMIN APIs
    // =========================================================

    /**
     * Create category.
     *
     * POST /api/categories
     */
    @PostMapping
    public ResponseEntity<?> createCategory(
            @RequestBody Category category,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Admin access required");
        }

        if (category.getName() == null
                || category.getName().trim().isEmpty()) {

            return ResponseEntity.badRequest()
                    .body("Category name is required");
        }

        if (category.getSlug() == null
                || category.getSlug().trim().isEmpty()) {

            return ResponseEntity.badRequest()
                    .body("Category slug is required");
        }

        String slug =
                category.getSlug().trim().toLowerCase();

        if (categoryRepository.existsBySlug(slug)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Category slug already exists");
        }

        category.setId(null);
        category.setSlug(slug);

        if (category.getDisplayOrder() == null) {
            category.setDisplayOrder(0);
        }

        category.setActive(true);

        if (category.getSubcategories() == null) {
            category.setSubcategories(new ArrayList<>());
        }

        Instant now = Instant.now();

        category.setCreatedAt(now);
        category.setUpdatedAt(now);

        Category saved =
                categoryRepository.save(category);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(saved);
    }

    /**
     * Update category.
     *
     * PUT /api/categories/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCategory(
            @PathVariable String id,
            @RequestBody Category incoming,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Admin access required");
        }

        Optional<Category> optionalCategory =
                categoryRepository.findById(id);

        if (optionalCategory.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Category not found");
        }

        Category existing =
                optionalCategory.get();

        // -----------------------------------------------------
        // BASIC INFORMATION
        // -----------------------------------------------------

        if (incoming.getName() != null
                && !incoming.getName().trim().isEmpty()) {

            existing.setName(
                    incoming.getName().trim());
        }

        // -----------------------------------------------------
        // SLUG
        // -----------------------------------------------------

        if (incoming.getSlug() != null
                && !incoming.getSlug().trim().isEmpty()) {

            String newSlug =
                    incoming.getSlug()
                            .trim()
                            .toLowerCase();

            if (!newSlug.equals(existing.getSlug())
                    && categoryRepository.existsBySlug(newSlug)) {

                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Category slug already exists");
            }

            existing.setSlug(newSlug);
        }

        // -----------------------------------------------------
        // OTHER INFORMATION
        // -----------------------------------------------------

        if (incoming.getDescription() != null) {
            existing.setDescription(
                    incoming.getDescription());
        }

        if (incoming.getIcon() != null) {
            existing.setIcon(
                    incoming.getIcon());
        }

        if (incoming.getImage() != null) {
            existing.setImage(
                    incoming.getImage());
        }

        if (incoming.getParentCategoryId() != null) {
            existing.setParentCategoryId(
                    incoming.getParentCategoryId());
        }

        if (incoming.getParentCategoryName() != null) {
            existing.setParentCategoryName(
                    incoming.getParentCategoryName());
        }

        if (incoming.getDisplayOrder() != null) {
            existing.setDisplayOrder(
                    incoming.getDisplayOrder());
        }

        if (incoming.getSubcategories() != null) {
            existing.setSubcategories(
                    incoming.getSubcategories());
        }

        existing.setActive(
                incoming.isActive());

        existing.setFeatured(
                incoming.isFeatured());

        existing.setMarketplaceEnabled(
                incoming.isMarketplaceEnabled());

        existing.setUpdatedAt(
                Instant.now());

        Category saved =
                categoryRepository.save(existing);

        return ResponseEntity.ok(saved);
    }

    /**
     * Soft delete category.
     *
     * DELETE /api/categories/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategory(
            @PathVariable String id,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Admin access required");
        }

        Optional<Category> optionalCategory =
                categoryRepository.findById(id);

        if (optionalCategory.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Category not found");
        }

        Category category =
                optionalCategory.get();

        /*
         * Soft delete.
         *
         * The MongoDB document remains available for
         * historical/reference purposes.
         */
        category.setActive(false);
        category.setMarketplaceEnabled(false);
        category.setUpdatedAt(Instant.now());

        categoryRepository.save(category);

        return ResponseEntity.ok(
                "Category deactivated successfully");
    }

    // =========================================================
    // ADMIN CHECK
    // =========================================================

    private boolean isAdmin(
            Authentication authentication) {

        if (authentication == null) {
            return false;
        }

        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(
                                authority.getAuthority())
                        ||
                        "ADMIN".equals(
                                authority.getAuthority()));
    }
}