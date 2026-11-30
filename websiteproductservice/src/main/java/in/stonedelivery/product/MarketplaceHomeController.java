package in.stonedelivery.product;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/marketplace")
public class MarketplaceHomeController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public MarketplaceHomeController(
            ProductRepository productRepository,
            CategoryRepository categoryRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/home")
    public Map<String, Object> getHomepage() {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("categories", categoryRepository.findAll());

        response.put(
                "featuredProducts",
                productRepository.findByActiveTrueAndFeaturedTrue()
        );

        response.put(
                "products",
                productRepository.findByActiveTrue()
        );

        response.put(
                "message",
                "HEMANTH marketplace homepage data"
        );

        return response;
    }
}