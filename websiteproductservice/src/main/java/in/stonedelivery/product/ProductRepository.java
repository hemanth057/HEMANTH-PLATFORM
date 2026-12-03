
package in.stonedelivery.product;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductRepository
        extends MongoRepository<Product, String> {

    java.util.Optional<Product> findBySku(String sku);

    List<Product> findBySkuStartingWith(String skuPrefix);

    List<Product> findBySkuIn(List<String> skus);

    // EXISTING CATALOG METHODS

    List<Product> findByActiveTrue();

    List<Product> findByCategoryAndActiveTrue(
            String category);

    List<Product> findByCategoryAndSubcategoryAndActiveTrue(
            String category,
            String subcategory);

    List<Product> findByProductTypeAndActiveTrue(
            String productType);

    List<Product> findByFeaturedTrueAndActiveTrue();

    List<Product> findBySellerIdAndActiveTrue(
            String sellerId);

    List<Product> findByCityAndActiveTrue(
            String city);

    List<Product> findByDeliveryAvailableTrueAndActiveTrue();

    List<Product> findByActiveTrueAndFeaturedTrue();

    // PAGINATED CATALOG

    Page<Product> findByActiveTrue(
            Pageable pageable);

    // SEARCH BY PRODUCT NAME

    Page<Product> findByActiveTrueAndNameContainingIgnoreCase(
            String name,
            Pageable pageable);

    // SEARCH BY CATEGORY

    Page<Product> findByActiveTrueAndCategoryIgnoreCase(
            String category,
            Pageable pageable);

    // SEARCH BY CATEGORY AND PRODUCT NAME

    Page<Product> findByActiveTrueAndCategoryIgnoreCaseAndNameContainingIgnoreCase(
            String category,
            String name,
            Pageable pageable);

    Page<Product> findByActiveTrueAndCategoryIgnoreCaseAndSubcategoryIgnoreCase(
            String category,
            String subcategory,
            Pageable pageable);

    // PRICE FILTER

    Page<Product> findByActiveTrueAndPriceBetween(
            double minimumPrice,
            double maximumPrice,
            Pageable pageable);

    // CATEGORY AND PRICE FILTER

    Page<Product> findByActiveTrueAndCategoryIgnoreCaseAndPriceBetween(
            String category,
            double minimumPrice,
            double maximumPrice,
            Pageable pageable);
}
