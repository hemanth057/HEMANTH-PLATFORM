package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class FashionCategoryDataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    public FashionCategoryDataInitializer(
            CategoryRepository categoryRepository) {

        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        createFashionCategory();
    }

    private void createFashionCategory() {

        String slug = "fashion";

        Category existing = categoryRepository
                .findBySlug(slug)
                .orElse(null);

        // Preserve an existing Fashion category.
        if (existing != null) {

            System.out.println(
                    "Existing category preserved: Fashion");

            return;
        }

        Category category = new Category();

        category.setId(null);

        category.setName("Fashion");

        category.setSlug(slug);

        category.setDescription(
                "Shop men's fashion, women's fashion, kids clothing, "
                + "footwear, ethnic wear, bags, watches, jewelry, "
                + "accessories and sportswear."
        );

        category.setIcon("👗");

        category.setImage(
                "https://images.unsplash.com/photo-1441986300917-64674bd600d8"
                + "?auto=format&fit=crop&w=1200&q=85"
        );

        category.setParentCategoryId(null);

        category.setParentCategoryName(null);

        category.setDisplayOrder(10);

        category.setActive(true);

        category.setFeatured(true);

        category.setMarketplaceEnabled(true);

        category.setSubcategories(
                new ArrayList<>(
                        Arrays.asList(

                                // Men's Fashion
                                "Men",
                                "Men T-Shirts",
                                "Men Shirts",
                                "Men Jeans",
                                "Men Trousers",
                                "Men Jackets",
                                "Men Hoodies",
                                "Men Ethnic Wear",
                                "Men Sportswear",

                                // Women's Fashion
                                "Women",
                                "Women Dresses",
                                "Women Tops",
                                "Women Kurtas",
                                "Women Sarees",
                                "Women Jeans",
                                "Women Leggings",
                                "Women Trousers",
                                "Women Jackets",
                                "Women Ethnic Wear",
                                "Women Sportswear",

                                // Kids Fashion
                                "Kids",
                                "Boys Clothing",
                                "Girls Clothing",
                                "Kids T-Shirts",
                                "Kids Dresses",
                                "Kids Jeans",
                                "Kids Ethnic Wear",
                                "Kids Sportswear",

                                // Footwear
                                "Footwear",
                                "Men Footwear",
                                "Women Footwear",
                                "Kids Footwear",
                                "Sports Shoes",
                                "Sneakers",
                                "Sandals",
                                "Formal Shoes",
                                "Slippers",

                                // Bags
                                "Bags",
                                "Handbags",
                                "Backpacks",
                                "School Bags",
                                "Travel Bags",
                                "Wallets",

                                // Accessories
                                "Accessories",
                                "Belts",
                                "Sunglasses",
                                "Caps",
                                "Scarves",
                                "Fashion Accessories",

                                // Watches and Jewelry
                                "Watches",
                                "Men Watches",
                                "Women Watches",
                                "Jewelry",
                                "Necklaces",
                                "Earrings",
                                "Bracelets",
                                "Rings",

                                // Other Fashion
                                "Ethnic Wear",
                                "Party Wear",
                                "Wedding Wear",
                                "Winter Wear",
                                "Sportswear",
                                "Activewear",
                                "Innerwear",
                                "Nightwear"
                        )
                )
        );

        Instant now = Instant.now();

        category.setCreatedAt(now);

        category.setUpdatedAt(now);

        categoryRepository.save(category);

        System.out.println(
                "Created marketplace category: Fashion"
        );
    }
}