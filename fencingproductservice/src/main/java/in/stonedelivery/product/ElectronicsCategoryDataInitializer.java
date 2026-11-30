
package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ElectronicsCategoryDataInitializer
        implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    public ElectronicsCategoryDataInitializer(
            CategoryRepository categoryRepository) {

        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        createElectronics();
    }

    private void createElectronics() {

        String slug = "electronics";

        Category existing = categoryRepository
                .findBySlug(slug)
                .orElse(null);

        // Preserve existing category and its marketplace data.
        if (existing != null) {
            System.out.println(
                    "Existing category preserved: Electronics");
            return;
        }

        Category category = new Category();

        category.setId(null);
        category.setName("Electronics");
        category.setSlug(slug);

        category.setDescription(
                "Mobiles, laptops, computers, televisions, audio, "
                + "cameras, home appliances and electronic accessories."
        );

        category.setIcon("📱");
        category.setImage(null);

        category.setParentCategoryId(null);
        category.setParentCategoryName(null);

        category.setDisplayOrder(11);

        category.setActive(true);
        category.setFeatured(true);
        category.setMarketplaceEnabled(true);

        category.setSubcategories(
                new ArrayList<>(
                        Arrays.asList(
                                "Mobiles",
                                "Smartphones",
                                "Laptops",
                                "Computers",
                                "Tablets",
                                "Televisions",
                                "Audio",
                                "Headphones",
                                "Speakers",
                                "Cameras",
                                "Home Appliances",
                                "Printers",
                                "Gaming",
                                "Smart Watches",
                                "Accessories",
                                "Computer Components",
                                "Networking",
                                "Storage Devices"
                        )
                )
        );

        Instant now = Instant.now();

        category.setCreatedAt(now);
        category.setUpdatedAt(now);

        categoryRepository.save(category);

        System.out.println(
                "Created marketplace category: Electronics");
    }
}
