package in.stonedelivery.product;



import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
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
@RequestMapping("/api/admin/catalog/fashion")
public class AdminFashionCatalogImportController {

    private static final int MAX_BATCH_SIZE = 1000;
    private static final int MAX_IMAGES = 8;

    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;

    @Value("${fashion.catalog.usd-to-inr:0}")
    private double usdToInr;

    public AdminFashionCatalogImportController(
            ProductRepository productRepository,
            ObjectMapper objectMapper) {

        this.productRepository = productRepository;
        this.objectMapper = objectMapper;
    }

    /*
     * Import catalogue in batches.
     *
     * First batch:
     * offset = 0
     *
     * Second batch:
     * offset = 1000
     *
     * Third batch:
     * offset = 2000
     *
     * External catalogue products always have:
     * stock = 0
     * sellerId = null
     * inventoryVerified = false
     *
     * They cannot be purchased until genuine seller inventory
     * is confirmed through the seller workflow.
     */

    @PostMapping(
        value = "/import",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> importFashionCatalog(

            @RequestParam("file")
            MultipartFile file,

            @RequestParam(defaultValue = "0")
            int offset,

            @RequestParam(defaultValue = "1000")
            int limit
    ) throws IOException {

        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Please upload products.json.");
        }

        if (offset < 0) {
            return ResponseEntity.badRequest()
                    .body("Offset cannot be negative.");
        }

        if (limit < 1 || limit > MAX_BATCH_SIZE) {
            return ResponseEntity.badRequest()
                    .body("Batch limit must be between 1 and 1000.");
        }

        if (usdToInr <= 0) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(
                        "Configure fashion.catalog.usd-to-inr "
                        + "in application.properties."
                    );
        }

        JsonNode root = objectMapper.readTree(
                file.getInputStream()
        );

        JsonNode products = root.isArray()
                ? root
                : root.path("products");

        if (!products.isArray()) {
            return ResponseEntity.badRequest()
                    .body(
                        "Invalid catalogue JSON. "
                        + "Expected a products array."
                    );
        }

        int totalProducts = products.size();

        if (offset >= totalProducts) {
            Map<String, Object> result = new HashMap<>();

            result.put("status", "completed");
            result.put("totalSourceProducts", totalProducts);
            result.put("offset", offset);
            result.put("productsImported", 0);
            result.put("message", "No more products to import.");

            return ResponseEntity.ok(result);
        }

        /*
         * Read existing Fashion SKUs only.
         * Grocery products are never updated or deleted.
         */

        Set<String> existingSkus = new HashSet<>();

        for (Product existing :
                productRepository.findByCategoryAndActiveTrue("Fashion")) {

            if (existing.getSku() != null) {
                existingSkus.add(
                    existing.getSku().trim().toUpperCase()
                );
            }
        }

        List<Product> batch = new ArrayList<>();

        int inspected = 0;
        int imported = 0;
        int skipped = 0;

        int end = Math.min(
                offset + limit,
                totalProducts
        );

        for (int index = offset; index < end; index++) {

            JsonNode source = products.get(index);

            inspected++;

            String externalId = text(source, "id");
            String title = text(source, "title");
            String handle = text(source, "handle");

            if (externalId.isBlank() || title.isBlank()) {
                skipped++;
                continue;
            }

            String sku = "LIVOSTYLE-" + externalId;

            if (existingSkus.contains(sku.toUpperCase())) {
                skipped++;
                continue;
            }

            /*
             * Read original USD catalogue price.
             */

            JsonNode priceNode = source.path("price");

            double usdPrice = number(
                    priceNode.path("min_usd"),
                    0
            );

            if (usdPrice <= 0) {
                usdPrice = firstVariantPrice(source);
            }

            if (usdPrice <= 0) {
                skipped++;
                continue;
            }

            double inrPrice = roundMoney(
                    usdPrice * usdToInr
            );

            if (inrPrice <= 0) {
                skipped++;
                continue;
            }

            Product product = new Product();

            product.setId(null);

            product.setName(title);
            product.setDescription(
                    text(source, "description")
            );

            product.setSku(sku);

            product.setBrand(
                    text(source, "vendor")
            );

            product.setManufacturer(
                    text(source, "vendor")
            );

            product.setCategory("Fashion");

            String productType = text(
                    source,
                    "product_type"
            );

            String subcategory = categoryName(source);

            product.setProductType(
                    productType.isBlank()
                    ? subcategory
                    : productType
            );

            product.setSubcategory(subcategory);

            /*
             * Prices are converted to INR.
             */

            product.setPrice(inrPrice);

            double compareUsd =
                    firstVariantComparePrice(source);

            double mrp = compareUsd > usdPrice
                    ? roundMoney(compareUsd * usdToInr)
                    : inrPrice;

            product.setMrp(mrp);

            /*
             * Product variant information.
             */

            product.setSize(
                    firstVariantOption(source, "Size")
            );

            product.setColor(
                    firstVariantOption(source, "Color")
            );

            product.setMaterial(
                    text(
                        source.path("metafields"),
                        "fabric"
                    )
            );

            product.setUnit("Piece");
            product.setMinimumOrder(1);

            /*
             * SAFETY:
             * External catalogue products are not verified
             * HEMANTH seller inventory.
             */

            product.setStock(0);
            product.setInventoryVerified(false);
            product.setInventoryVerifiedAt(null);
            product.setInventorySource("EXTERNAL_CATALOG_ONLY");

            product.setActive(true);
            product.setFeatured(false);

            product.setDeliveryAvailable(false);

            product.setSellerId(null);

            product.setSellerName(
                    "Livostyle catalog reference"
            );

            product.setSellerType(
                    "CATALOG_REFERENCE"
            );

            product.setCondition(
                    "CATALOG_REFERENCE"
            );

            product.setCountryOfOrigin(
                    text(
                        source.path("metafields"),
                        "country_of_origin"
                    )
            );

            /*
             * Actual external product image URLs.
             */

            product.setImages(
                    readImages(source)
            );

            /*
             * Search keywords.
             */

            List<String> keywords = new ArrayList<>();

            keywords.add(title);
            keywords.add(productType);
            keywords.add(subcategory);

            keywords.addAll(
                    readTags(source)
            );

            product.setSearchKeywords(keywords);

            /*
             * Source information and catalogue metadata.
             */

            Map<String, Object> specifications =
                    new HashMap<>();

            specifications.put(
                    "catalogSource",
                    "Livostyle Open Data"
            );

            specifications.put(
                    "sourceProductUrl",
                    text(source, "url")
            );

            specifications.put(
                    "sourceCurrency",
                    "USD"
            );

            specifications.put(
                    "sourcePriceUsd",
                    usdPrice
            );

            specifications.put(
                    "convertedPriceCurrency",
                    "INR"
            );

            specifications.put(
                    "catalogOnly",
                    true
            );

            specifications.put(
                    "sellerInventoryConfirmed",
                    false
            );

            specifications.put(
                    "sourceHandle",
                    handle
            );

            /*
             * External catalogue ratings are kept as source
             * information, not represented as HEMANTH reviews.
             */

            JsonNode reviews = source.path("reviews");

            if (reviews.isObject()) {

                specifications.put(
                        "sourceRating",
                        number(reviews.path("rating"), 0)
                );

                specifications.put(
                        "sourceReviewCount",
                        number(reviews.path("count"), 0)
                );
            }

            /*
             * Preserve available fabric and product attributes.
             */

            JsonNode metafields =
                    source.path("metafields");

            if (metafields.isObject()) {

                Iterator<Map.Entry<String, JsonNode>> fields =
                        metafields.fields();

                while (fields.hasNext()) {

                    Map.Entry<String, JsonNode> field =
                            fields.next();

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

            existingSkus.add(
                    sku.toUpperCase()
            );

            imported++;
        }

        /*
         * Save only the new Fashion products.
         */

        if (!batch.isEmpty()) {
            productRepository.saveAll(batch);
        }

        /*
         * Import report.
         */

        int nextOffset = end;

        Map<String, Object> result = new HashMap<>();

        result.put("status", "completed");

        result.put(
                "category",
                "Fashion"
        );

        result.put(
                "source",
                "Livostyle Open Data"
        );

        result.put(
                "totalSourceProducts",
                totalProducts
        );

        result.put(
                "offset",
                offset
        );

        result.put(
                "nextOffset",
                nextOffset
        );

        result.put(
                "productsInspected",
                inspected
        );

        result.put(
                "productsImported",
                imported
        );

        result.put(
                "productsSkipped",
                skipped
        );

        result.put(
                "stockForImportedProducts",
                0
        );

        result.put(
                "inventoryVerified",
                false
        );

        result.put(
                "currency",
                "INR"
        );

        result.put(
                "checkoutEnabled",
                false
        );

        result.put(
                "moreProductsAvailable",
                nextOffset < totalProducts
        );

        return ResponseEntity.ok(result);
    }

    private String text(
            JsonNode node,
            String field) {

        JsonNode value = node.path(field);

        if (value.isMissingNode() || value.isNull()) {
            return "";
        }

        return value.asText("").trim();
    }

    private double number(
            JsonNode node,
            double fallback) {

        if (node == null ||
            node.isMissingNode() ||
            node.isNull()) {

            return fallback;
        }

        try {
            return node.asDouble(fallback);
        } catch (Exception ex) {
            return fallback;
        }
    }

    private double roundMoney(double value) {

        return Math.round(value * 100.0) / 100.0;
    }

    private double firstVariantPrice(JsonNode product) {

        JsonNode variants = product.path("variants");

        if (!variants.isArray() || variants.isEmpty()) {
            return 0;
        }

        return number(
                variants.get(0).path("price_usd"),
                0
        );
    }

    private double firstVariantComparePrice(
            JsonNode product) {

        JsonNode variants = product.path("variants");

        if (!variants.isArray() || variants.isEmpty()) {
            return 0;
        }

        return number(
                variants.get(0).path("compare_at_price_usd"),
                0
        );
    }

    private String firstVariantOption(
            JsonNode product,
            String optionName) {

        JsonNode variants = product.path("variants");

        if (!variants.isArray() || variants.isEmpty()) {
            return "";
        }

        JsonNode options =
                variants.get(0).path("options");

        return text(options, optionName);
    }

    private String categoryName(JsonNode product) {

        String productType = text(
                product,
                "product_type"
        );

        if (!productType.isBlank()) {
            return productType;
        }

        String category = text(
                product.path("category"),
                "name"
        );

        return category.isBlank()
                ? "Women"
                : category;
    }

    private List<String> readImages(JsonNode product) {

        List<String> images = new ArrayList<>();

        JsonNode imageArray = product.path("images");

        if (imageArray.isArray()) {

            for (JsonNode image : imageArray) {

                String url = text(image, "url");

                if (url.isBlank() && image.isTextual()) {
                    url = image.asText();
                }

                if (isHttpUrl(url) &&
                    images.size() < MAX_IMAGES) {

                    images.add(url);
                }
            }
        }

        if (images.isEmpty()) {

            String featured = text(
                    product,
                    "featured_image_url"
            );

            if (isHttpUrl(featured)) {
                images.add(featured);
            }
        }

        return images;
    }

    private List<String> readTags(JsonNode product) {

        List<String> tags = new ArrayList<>();

        JsonNode tagArray = product.path("tags");

        if (tagArray.isArray()) {

            for (JsonNode tag : tagArray) {

                if (tag.isTextual()) {
                    tags.add(tag.asText());
                }
            }
        }

        return tags;
    }

    private boolean isHttpUrl(String value) {

        return value != null &&
                (
                    value.startsWith("https://") ||
                    value.startsWith("http://")
                );
    }
}
