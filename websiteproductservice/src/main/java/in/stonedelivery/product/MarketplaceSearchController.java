package in.stonedelivery.product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Marketplace search endpoint.
 *
 * The response remains a JSON array for compatibility with marketplace.html.
 * Filtering, sorting and paging are performed by MongoDB so that a large
 * catalogue is not loaded into application memory for every request.
 */
@RestController
@RequestMapping("/api/marketplace")
public class MarketplaceSearchController {

    private static final int DEFAULT_PAGE_SIZE = 24;
    private static final int MAX_PAGE_SIZE = 60;

    private final MongoTemplate mongoTemplate;

    public MarketplaceSearchController(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @GetMapping("/search")
    public List<Product> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String subcategory,
            @RequestParam(required = false) String productType,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String seller,
            @RequestParam(required = false) String sellerId,
            @RequestParam(required = false) Boolean delivery,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "24") int size) {

        if (page < 0 || page > 10000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid page number.");
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and " + MAX_PAGE_SIZE + ".");
        }

        List<Criteria> filters = new ArrayList<>();
        filters.add(Criteria.where("active").is(true));

        String cleanKeyword = clean(keyword);
        String cleanCategory = trim(category);
        String cleanSubcategory = trim(subcategory);
        String cleanProductType = trim(productType);
        String cleanCity = trim(city);
        String cleanSeller = trim(seller);
        String cleanSellerId = trim(sellerId);

        if (!cleanKeyword.isEmpty()) {
            Pattern pattern = Pattern.compile(
                    Pattern.quote(cleanKeyword), Pattern.CASE_INSENSITIVE);
            filters.add(new Criteria().orOperator(
                    Criteria.where("name").regex(pattern),
                    Criteria.where("description").regex(pattern),
                    Criteria.where("category").regex(pattern),
                    Criteria.where("subcategory").regex(pattern),
                    Criteria.where("productType").regex(pattern),
                    Criteria.where("sellerName").regex(pattern),
                    Criteria.where("city").regex(pattern),
                    Criteria.where("location").regex(pattern),
                    Criteria.where("size").regex(pattern),
                    Criteria.where("brand").regex(pattern),
                    Criteria.where("searchKeywords").regex(pattern)
            ));
        }

        if (!cleanCategory.isEmpty()) {
            filters.add(Criteria.where("category").regex(
                    "^" + Pattern.quote(cleanCategory) + "$", "i"));
        }
        if (!cleanSubcategory.isEmpty()) {
            filters.add(Criteria.where("subcategory").regex(
                    "^" + Pattern.quote(cleanSubcategory) + "$", "i"));
        }
        if (!cleanProductType.isEmpty()) {
            filters.add(Criteria.where("productType").regex(
                    "^" + Pattern.quote(cleanProductType) + "$", "i"));
        }
        if (!cleanCity.isEmpty()) {
            filters.add(new Criteria().orOperator(
                    Criteria.where("city").regex(Pattern.quote(cleanCity), "i"),
                    Criteria.where("location").regex(Pattern.quote(cleanCity), "i")
            ));
        }
        if (!cleanSeller.isEmpty()) {
            filters.add(Criteria.where("sellerName").regex(
                    Pattern.quote(cleanSeller), "i"));
        }
        if (!cleanSellerId.isEmpty()) {
            filters.add(Criteria.where("sellerId").is(cleanSellerId));
        }
        if (delivery != null) {
            filters.add(Criteria.where("deliveryAvailable").is(delivery));
        }

        Criteria combined = new Criteria().andOperator(
                filters.toArray(new Criteria[0]));

        Query query = new Query(combined);
        query.with(resolveSort(sort));
        query.skip((long) page * size);
        query.limit(size);

        return mongoTemplate.find(query, Product.class);
    }

    private Sort resolveSort(String sort) {
        String value = clean(sort);
        return switch (value) {
            case "price-low", "price-low-to-high", "low-price" ->
                    Sort.by(Sort.Order.asc("price"), Sort.Order.asc("_id"));
            case "price-high", "price-high-to-low", "high-price" ->
                    Sort.by(Sort.Order.desc("price"), Sort.Order.asc("_id"));
            case "newest", "latest" ->
                    Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("_id"));
            case "oldest" ->
                    Sort.by(Sort.Order.asc("createdAt"), Sort.Order.asc("_id"));
            default ->
                    Sort.by(Sort.Order.desc("featured"),
                            Sort.Order.desc("createdAt"),
                            Sort.Order.asc("_id"));
        };
    }

    private String clean(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
