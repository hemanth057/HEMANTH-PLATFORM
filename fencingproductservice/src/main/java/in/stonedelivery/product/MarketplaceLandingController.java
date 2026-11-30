package in.stonedelivery.product;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/marketplace")
public class MarketplaceLandingController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public MarketplaceLandingController(
            ProductRepository productRepository,
            CategoryRepository categoryRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/landing")
    public Map<String, Object> getMarketplaceLanding() {

        Map<String, Object> response =
                new LinkedHashMap<>();

        List<Category> categories =
                categoryRepository.findAll();

        List<Product> featuredProducts =
                productRepository
                        .findByActiveTrueAndFeaturedTrue();

        List<Product> products =
                productRepository
                        .findByActiveTrue();

        response.put("categories", categories);
        response.put("featuredProducts", featuredProducts);
        response.put("products", products);
        response.put(
                "message",
                "Welcome to HEMANTH marketplace");

        return response;
    }
}