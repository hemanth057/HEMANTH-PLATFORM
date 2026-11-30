
package in.stonedelivery.product;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/marketplace")
public class MarketplaceSearchController {

    private final ProductRepository productRepository;

    public MarketplaceSearchController(
            ProductRepository productRepository) {
        this.productRepository = productRepository;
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
            @RequestParam(required = false) String sort) {

        List<Product> products =
                productRepository.findByActiveTrue();

        List<Product> results = new ArrayList<>();

        String cleanKeyword = clean(keyword);
        String cleanCategory = clean(category);
        String cleanSubcategory = clean(subcategory);
        String cleanProductType = clean(productType);
        String cleanCity = clean(city);
        String cleanSeller = clean(seller);
        String cleanSellerId = clean(sellerId);

        for (Product product : products) {

            if (product == null) {
                continue;
            }

            boolean matches = true;

            if (!cleanKeyword.isEmpty()) {

                boolean nameMatch =
                        contains(product.getName(), cleanKeyword);

                boolean descriptionMatch =
                        contains(product.getDescription(), cleanKeyword);

                boolean categoryMatch =
                        contains(product.getCategory(), cleanKeyword);

                boolean subcategoryMatch =
                        contains(product.getSubcategory(), cleanKeyword);

                boolean productTypeMatch =
                        contains(product.getProductType(), cleanKeyword);

                boolean sellerMatch =
                        contains(product.getSellerName(), cleanKeyword);

                boolean cityMatch =
                        contains(product.getCity(), cleanKeyword);

                boolean locationMatch =
                        contains(product.getLocation(), cleanKeyword);

                boolean sizeMatch =
                        contains(product.getSize(), cleanKeyword);

                if (!nameMatch
                        && !descriptionMatch
                        && !categoryMatch
                        && !subcategoryMatch
                        && !productTypeMatch
                        && !sellerMatch
                        && !cityMatch
                        && !locationMatch
                        && !sizeMatch) {
                    matches = false;
                }
            }

            if (matches
                    && !cleanCategory.isEmpty()
                    && !equalsIgnoreCase(
                            product.getCategory(), cleanCategory)) {
                matches = false;
            }

            if (matches
                    && !cleanSubcategory.isEmpty()
                    && !equalsIgnoreCase(
                            product.getSubcategory(), cleanSubcategory)) {
                matches = false;
            }

            if (matches
                    && !cleanProductType.isEmpty()
                    && !equalsIgnoreCase(
                            product.getProductType(), cleanProductType)) {
                matches = false;
            }

            if (matches
                    && !cleanCity.isEmpty()
                    && !contains(product.getCity(), cleanCity)) {
                matches = false;
            }

            if (matches
                    && !cleanSeller.isEmpty()
                    && !contains(product.getSellerName(), cleanSeller)) {
                matches = false;
            }

            if (matches
                    && !cleanSellerId.isEmpty()
                    && !equalsIgnoreCase(
                            product.getSellerId(), cleanSellerId)) {
                matches = false;
            }

            if (matches && delivery != null) {

                if (delivery && !product.isDeliveryAvailable()) {
                    matches = false;
                }

                if (!delivery && product.isDeliveryAvailable()) {
                    matches = false;
                }
            }

            if (matches) {
                results.add(product);
            }
        }

        applySorting(results, sort);

        return results;
    }

    private void applySorting(
            List<Product> products,
            String sort) {

        String cleanSort = clean(sort);

        if (cleanSort.isEmpty()
                || "recommended".equals(cleanSort)) {

            products.sort(
                    Comparator
                            .comparing(
                                    Product::isFeatured,
                                    Comparator.reverseOrder())
                            .thenComparing(
                                    Product::getCreatedAt,
                                    Comparator.nullsLast(
                                            Comparator.reverseOrder())));
            return;
        }

        if ("price-low".equals(cleanSort)
                || "price-low-to-high".equals(cleanSort)
                || "low-price".equals(cleanSort)) {

            products.sort(
                    Comparator.comparingLong(
                            Product::getPricePaise));
            return;
        }

        if ("price-high".equals(cleanSort)
                || "price-high-to-low".equals(cleanSort)
                || "high-price".equals(cleanSort)) {

            products.sort(
                    Comparator.comparingLong(
                            Product::getPricePaise).reversed());
            return;
        }

        if ("newest".equals(cleanSort)
                || "latest".equals(cleanSort)) {

            products.sort(
                    Comparator.comparing(
                            Product::getCreatedAt,
                            Comparator.nullsLast(
                                    Comparator.reverseOrder())));
            return;
        }

        if ("oldest".equals(cleanSort)) {

            products.sort(
                    Comparator.comparing(
                            Product::getCreatedAt,
                            Comparator.nullsLast(
                                    Comparator.naturalOrder())));
            return;
        }

        products.sort(
                Comparator
                        .comparing(
                                Product::isFeatured,
                                Comparator.reverseOrder())
                        .thenComparing(
                                Product::getCreatedAt,
                                Comparator.nullsLast(
                                        Comparator.reverseOrder())));
    }

    private String clean(String value) {

        if (value == null) {
            return "";
        }

        return value.trim().toLowerCase(Locale.ROOT);
    }

    private boolean contains(
            String value,
            String search) {

        if (value == null
                || search == null
                || search.isEmpty()) {
            return false;
        }

        return value.toLowerCase(Locale.ROOT).contains(search);
    }

    private boolean equalsIgnoreCase(
            String value,
            String expected) {

        if (value == null || expected == null) {
            return false;
        }

        return value.equalsIgnoreCase(expected);
    }
}
