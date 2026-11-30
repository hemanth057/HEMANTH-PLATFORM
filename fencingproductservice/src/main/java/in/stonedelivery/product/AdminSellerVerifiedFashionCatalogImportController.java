
package in.stonedelivery.product;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/admin/catalog/fashion/verified")
public class AdminSellerVerifiedFashionCatalogImportController {

    private static final int MAX_IMPORT = 1000;
    private static final int MAX_IMAGES = 8;
    private static final long MAX_FILE_SIZE = 10L * 1024L * 1024L;

    private final ProductRepository productRepository;
    private final SellerRepository sellerRepository;
    private final ObjectMapper objectMapper;

    public AdminSellerVerifiedFashionCatalogImportController(
            ProductRepository productRepository,
            SellerRepository sellerRepository,
            ObjectMapper objectMapper) {

        this.productRepository = productRepository;
        this.sellerRepository = sellerRepository;
        this.objectMapper = objectMapper;
    }

    @PostMapping(
            value = "/import",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> importFashionCatalog(
            @RequestParam("file") MultipartFile file) {

        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("Please upload a Fashion catalogue JSON file.");
            }

            if (file.getSize() > MAX_FILE_SIZE) {
                return ResponseEntity.badRequest()
                        .body("Catalogue file must not exceed 10 MB.");
            }

            JsonNode root = objectMapper.readTree(file.getInputStream());

            if (root == null || !root.isObject()) {
                return ResponseEntity.badRequest()
                        .body("Invalid catalogue JSON object.");
            }

            String sellerId = text(root, "sellerId");

            if (sellerId.isBlank()) {
                return ResponseEntity.badRequest()
                        .body("A real sellerId is required.");
            }

            Seller seller = sellerRepository.findById(sellerId)
                    .orElse(null);

            if (seller == null) {
                return ResponseEntity.badRequest()
                        .body("Seller does not exist. Register the seller first.");
            }

            if (!seller.isActive() || !seller.isVerified()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Only active, verified sellers can publish Fashion products.");
            }

            JsonNode products = root.path("products");

            if (!products.isArray()) {
                return ResponseEntity.badRequest()
                        .body("Catalogue must contain a products array.");
            }

            Set<String> existingSkus = new HashSet<>();

            for (Product existing : productRepository.findAll()) {
                if (existing.getSku() != null) {
                    existingSkus.add(
                            existing.getSku().trim().toUpperCase()
                    );
                }
            }

            List<Product> batch = new ArrayList<>();

            int inspected = 0;
            int skipped = 0;

            Iterator<JsonNode> iterator = products.elements();

            while (iterator.hasNext() && inspected < MAX_IMPORT) {

                JsonNode source = iterator.next();
                inspected++;

                String name = text(source, "name");
                String sku = text(source, "sku");
                String brand = text(source, "brand");
                String subcategory = text(source, "subcategory");
                String productType = text(source, "productType");
                String description = text(source, "description");

                if (name.isBlank()
                        || sku.isBlank()
                        || brand.isBlank()
                        || subcategory.isBlank()
                        || description.isBlank()) {

                    skipped++;
                    continue;
                }

                String normalizedSku = sku.toUpperCase();

                if (existingSkus.contains(normalizedSku)) {
                    skipped++;
                    continue;
                }

                double price = decimal(source, "price", 0);
                double mrp = decimal(source, "mrp", price);
                int stock = integer(source, "stock", 0);

                if (price <= 0 || mrp < price || stock <= 0) {
                    skipped++;
                    continue;
                }

                /*
                 * Seller must explicitly confirm inventory.
                 * Missing or false values are rejected.
                 */
                if (!source.path("inventoryConfirmed").asBoolean(false)) {
                    skipped++;
                    continue;
                }

                String catalogueSource = text(root, "catalogueSource");
                String catalogueUrl = text(root, "catalogueUrl");
                String imageSource = text(source, "imageSource");

                if (catalogueSource.isBlank()
                        || imageSource.isBlank()
                        || !isHttpsUrl(catalogueUrl)) {

                    skipped++;
                    continue;
                }

                List<String> images = readImages(source.path("imageUrls"));

                if (images.isEmpty() || images.size() > MAX_IMAGES) {
                    skipped++;
                    continue;
                }

                Product product = new Product();

                product.setName(name);
                product.setDescription(description);
                product.setSku(sku);
                product.setBrand(brand);

                product.setManufacturer(
                        text(source, "manufacturer").isBlank()
                                ? brand
                                : text(source, "manufacturer")
                );

                product.setModelNumber(text(source, "modelNumber"));

                product.setCategory("Fashion");
                product.setSubcategory(subcategory);

                product.setProductType(
                        productType.isBlank() ? subcategory : productType
                );

                product.setUnit("Piece");
                product.setSize(text(source, "size"));
                product.setColor(text(source, "color"));
                product.setMaterial(text(source, "material"));
                product.setWeight(text(source, "weight"));
                product.setDimensions(text(source, "dimensions"));
                product.setCondition("NEW");
                product.setWarranty(text(source, "warranty"));

                product.setCountryOfOrigin(
                        text(source, "countryOfOrigin")
                );

                product.setPrice(price);
                product.setMrp(mrp);

                product.setImages(images);
                product.setStock(stock);

                product.setMinimumOrder(
                        Math.max(1, integer(source, "minimumOrder", 1))
                );

                product.setInventoryVerified(true);
                product.setInventoryVerifiedAt(LocalDateTime.now());

                product.setInventorySource(
                        "VERIFIED_SELLER_CONFIRMATION"
                );

                product.setSupplierId(text(source, "supplierId"));
                product.setSupplierSku(text(source, "supplierSku"));

                product.setCatalogueSource(catalogueSource);

                product.setSupplierLastSyncedAt(LocalDateTime.now());

                product.setActive(true);
                product.setFeatured(false);

                product.setSellerId(seller.getId());

                String sellerName = seller.getBusinessName();

                if (sellerName == null || sellerName.isBlank()) {
                    sellerName = seller.getName();
                }

                product.setSellerName(sellerName);
                product.setSellerType(seller.getSellerType());

                product.setLocation(seller.getAddress());
                product.setCity(seller.getCity());
                product.setState(seller.getState());

                product.setLatitude(seller.getLatitude());
                product.setLongitude(seller.getLongitude());

                product.setDeliveryAvailable(
                        source.path("deliveryAvailable").asBoolean(false)
                );

                product.setDeliveryArea(text(source, "deliveryArea"));

                List<String> bulletPoints =
                        readStringArray(source.path("bulletPoints"));

                product.setBulletPoints(bulletPoints);

                List<String> keywords = new ArrayList<>();

                keywords.add(name);
                keywords.add(brand);
                keywords.add(subcategory);

                keywords.addAll(
                        readStringArray(source.path("searchKeywords"))
                );

                product.setSearchKeywords(keywords);

                Map<String, Object> specifications = new HashMap<>();

                specifications.put("imageSource", imageSource);
                specifications.put("catalogueUrl", catalogueUrl);
                specifications.put("catalogueSource", catalogueSource);
                specifications.put("inventoryConfirmed", true);

                specifications.put(
                        "inventoryConfirmationMethod",
                        "SELLER_CONFIRMED_IN_UPLOADED_CATALOGUE"
                );

                JsonNode suppliedSpecs = source.path("specifications");

                if (suppliedSpecs.isObject()) {

                    Iterator<Map.Entry<String, JsonNode>> fields =
                            suppliedSpecs.fields();

                    while (fields.hasNext()) {

                        Map.Entry<String, JsonNode> field = fields.next();

                        specifications.put(
                                field.getKey(),
                                field.getValue().asText()
                        );
                    }
                }

                product.setSpecifications(specifications);

                LocalDateTime now = LocalDateTime.now();

                product.setCreatedAt(now);
                product.setUpdatedAt(now);

                batch.add(product);

                existingSkus.add(normalizedSku);
            }

            if (!batch.isEmpty()) {
                productRepository.saveAll(batch);
            }

            Map<String, Object> result = new HashMap<>();

            result.put("status", "completed");
            result.put("category", "Fashion");

            result.put("sellerId", seller.getId());

            result.put(
                    "sellerName",
                    seller.getBusinessName() == null
                            || seller.getBusinessName().isBlank()
                            ? seller.getName()
                            : seller.getBusinessName()
            );

            result.put("productsInspected", inspected);
            result.put("productsImported", batch.size());
            result.put("productsSkipped", skipped);

            result.put("maximumImportPerRequest", MAX_IMPORT);
            result.put("currency", "INR");

            result.put(
                    "inventoryRule",
                    "Only seller-confirmed positive stock is imported."
            );

            result.put(
                    "imageRule",
                    "Only supplied HTTPS image URLs are accepted."
            );

            return ResponseEntity.ok(result);

        } catch (Exception exception) {

            return ResponseEntity.badRequest()
                    .body("Fashion catalogue import failed: "
                            + exception.getMessage());
        }
    }

    private String text(JsonNode node, String field) {

        JsonNode value = node.path(field);

        if (value.isMissingNode() || value.isNull()) {
            return "";
        }

        return value.asText("").trim();
    }

    private double decimal(
            JsonNode node,
            String field,
            double fallback) {

        JsonNode value = node.path(field);

        if (value.isMissingNode() || value.isNull()) {
            return fallback;
        }

        try {

            double result = value.asDouble(fallback);

            if (Double.isNaN(result) || Double.isInfinite(result)) {
                return fallback;
            }

            return result;

        } catch (Exception exception) {
            return fallback;
        }
    }

    private int integer(
            JsonNode node,
            String field,
            int fallback) {

        JsonNode value = node.path(field);

        if (value.isMissingNode() || value.isNull()) {
            return fallback;
        }

        try {
            return value.asInt(fallback);
        } catch (Exception exception) {
            return fallback;
        }
    }

    private List<String> readImages(JsonNode node) {

        List<String> images = new ArrayList<>();

        if (!node.isArray()) {
            return images;
        }

        for (JsonNode item : node) {

            String url = item.asText("").trim();

            if (isHttpsUrl(url) && !isPlaceholderUrl(url)) {
                images.add(url);
            }
        }

        return images;
    }

    private List<String> readStringArray(JsonNode node) {

        List<String> values = new ArrayList<>();

        if (!node.isArray()) {
            return values;
        }

        for (JsonNode item : node) {

            String value = item.asText("").trim();

            if (!value.isBlank()) {
                values.add(value);
            }
        }

        return values;
    }

    private boolean isHttpsUrl(String value) {

        if (value == null || value.isBlank()) {
            return false;
        }

        try {

            URI uri = URI.create(value.trim());

            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null
                    && !uri.getHost().isBlank();

        } catch (Exception exception) {
            return false;
        }
    }

    private boolean isPlaceholderUrl(String value) {

        String lower = value.toLowerCase();

        return lower.contains("example.com")
                || lower.contains("placeholder")
                || lower.contains("your-image")
                || lower.contains("replace-this")
                || lower.contains("dummy-image")
                || lower.contains("test-image");
    }
}
