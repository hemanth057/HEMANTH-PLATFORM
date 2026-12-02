
package in.stonedelivery.product;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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

@RestController
@RequestMapping("/api/products/catalog")
public class ProductCatalogController {

    private final MongoTemplate mongoTemplate;

    public ProductCatalogController(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @GetMapping("/category-page")
    public Map<String, Object> getCategoryPage(
            @RequestParam String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "24") int size) {
        if (category == null || category.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category is required.");
        }
        if (page < 0 || page > 10000 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination parameters.");
        }

        Criteria criteria = new Criteria().andOperator(
                Criteria.where("active").is(true),
                Criteria.where("category").regex("^" + escapeRegex(category.trim()) + "$", "i"));
        long total = mongoTemplate.count(new Query(criteria), Product.class);
        Query query = new Query(criteria)
                .with(Sort.by(Sort.Order.desc("featured"), Sort.Order.desc("createdAt")))
                .skip((long) page * size)
                .limit(size);
        List<Product> products = mongoTemplate.find(query, Product.class);
        long pages = total == 0 ? 0 : (long) Math.ceil((double) total / size);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("content", products);
        response.put("page", page);
        response.put("size", size);
        response.put("totalElements", total);
        response.put("totalPages", pages);
        response.put("hasNext", page + 1 < pages);
        return response;
    }

    @GetMapping
    public Map<String, Object> getCatalogue(
            @RequestParam String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String subcategory,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "all") String availability,
            @RequestParam(defaultValue = "recommended") String sort) {

        if (category == null || category.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Category is required.");
        }

        if (page < 0 || page > 10000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid page number.");
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100.");
        }

        if (minPrice != null && minPrice < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Minimum price cannot be negative.");
        }

        if (maxPrice != null && maxPrice < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Maximum price cannot be negative.");
        }

        if (minPrice != null && maxPrice != null
                && minPrice > maxPrice) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum price cannot exceed maximum price.");
        }

        List<Criteria> conditions = new ArrayList<>();

        conditions.add(Criteria.where("active").is(true));
        conditions.add(Criteria.where("category").is(category));
        conditions.add(Criteria.where("sellerId").exists(true).ne(null).ne(""));

        if (search != null && !search.isBlank()) {
            String term = search.trim();

            Criteria textSearch = new Criteria().orOperator(
                    Criteria.where("name").regex(escapeRegex(term), "i"),
                    Criteria.where("brand").regex(escapeRegex(term), "i"),
                    Criteria.where("manufacturer").regex(escapeRegex(term), "i"),
                    Criteria.where("modelNumber").regex(escapeRegex(term), "i"),
                    Criteria.where("sku").regex(escapeRegex(term), "i"),
                    Criteria.where("description").regex(escapeRegex(term), "i"),
                    Criteria.where("subcategory").regex(escapeRegex(term), "i")
            );

            conditions.add(textSearch);
        }

        if (brand != null && !brand.isBlank()) {
            conditions.add(
                    Criteria.where("brand").is(brand.trim()));
        }

        if (subcategory != null && !subcategory.isBlank()) {
            conditions.add(
                    Criteria.where("subcategory").is(subcategory.trim()));
        }

        if (city != null && !city.isBlank()) {
            conditions.add(
                    Criteria.where("city").regex(
                            "^" + escapeRegex(city.trim()) + "$", "i"));
        }

        if (state != null && !state.isBlank()) {
            conditions.add(
                    Criteria.where("state").regex(
                            "^" + escapeRegex(state.trim()) + "$", "i"));
        }

        if (minPrice != null || maxPrice != null) {
            Criteria priceCriteria = Criteria.where("price");

            if (minPrice != null && maxPrice != null) {
                priceCriteria.gte(minPrice).lte(maxPrice);
            } else if (minPrice != null) {
                priceCriteria.gte(minPrice);
            } else {
                priceCriteria.lte(maxPrice);
            }

            conditions.add(priceCriteria);
        }

        if ("available".equalsIgnoreCase(availability)) {
            conditions.add(Criteria.where("stock").gt(0));
        } else if ("unavailable".equalsIgnoreCase(availability)) {
            conditions.add(new Criteria().orOperator(
                    Criteria.where("stock").lte(0),
                    Criteria.where("stock").exists(false)
            ));
        } else if (!"all".equalsIgnoreCase(availability)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid availability filter.");
        }

        Criteria combined = new Criteria().andOperator(
                conditions.toArray(new Criteria[0]));

        Query countQuery = new Query(combined);
        long totalElements = mongoTemplate.count(
                countQuery, Product.class);

        Query dataQuery = new Query(combined);
        dataQuery.with(Sort.by(resolveSort(sort)));
        dataQuery.skip((long) page * size);
        dataQuery.limit(size);

        List<Product> products = mongoTemplate.find(
                dataQuery, Product.class);

        // Brand and subcategory facets are based on genuine seller listings
        Query facetQuery = new Query();
        facetQuery.addCriteria(
                Criteria.where("active").is(true)
                        .and("category").is(category)
                        .and("sellerId").exists(true).ne(null).ne(""));

        List<String> brands = mongoTemplate.query(Product.class)
                .distinct("brand")
                .matching(facetQuery)
                .as(String.class)
                .all()
                .stream()
                .filter(value -> value != null && !value.isBlank())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        List<String> subcategories = mongoTemplate.query(Product.class)
                .distinct("subcategory")
                .matching(facetQuery)
                .as(String.class)
                .all()
                .stream()
                .filter(value -> value != null && !value.isBlank())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        long totalPages = totalElements == 0
                ? 0
                : (long) Math.ceil((double) totalElements / size);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("content", products);
        response.put("category", category);
        response.put("page", page);
        response.put("size", size);
        response.put("totalElements", totalElements);
        response.put("totalPages", totalPages);
        response.put("hasNext", page + 1 < totalPages);
        response.put("hasPrevious", page > 0);
        response.put("brands", brands);
        response.put("subcategories", subcategories);
        response.put("source", "HEMANTH_SELLER_CATALOGUE");

        return response;
    }

    private Sort.Order resolveSort(String sort) {
        if (sort == null) {
            return Sort.Order.desc("featured");
        }

        return switch (sort.toLowerCase(Locale.ROOT).trim()) {
            case "price-low" -> Sort.Order.asc("price");
            case "price-high" -> Sort.Order.desc("price");
            case "newest" -> Sort.Order.desc("createdAt");
            case "name" -> Sort.Order.asc("name");
            case "stock" -> Sort.Order.desc("stock");
            default -> Sort.Order.desc("featured");
        };
    }

    private String escapeRegex(String value) {
        return value.replaceAll(
                "([\\\\.\\[\\]{}()*+?^$|])", "\\\\$1");
    }
}
