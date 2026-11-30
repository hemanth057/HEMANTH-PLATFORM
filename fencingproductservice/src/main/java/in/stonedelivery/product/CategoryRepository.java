package in.stonedelivery.product;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface CategoryRepository extends MongoRepository<Category, String> {

    List<Category> findByActiveTrueOrderByDisplayOrderAsc();

    List<Category> findByActiveTrueAndFeaturedTrueOrderByDisplayOrderAsc();

    List<Category> findByMarketplaceEnabledTrueAndActiveTrueOrderByDisplayOrderAsc();

    List<Category> findByParentCategoryIdAndActiveTrueOrderByDisplayOrderAsc(
            String parentCategoryId);

    Optional<Category> findBySlug(String slug);

    Optional<Category> findBySlugAndActiveTrue(String slug);

    boolean existsBySlug(String slug);

    boolean existsByName(String name);
}