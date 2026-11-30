
package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class CategoryDataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    public CategoryDataInitializer(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {

        System.out.println("Starting marketplace category initialization...");

        createConstructionAndFencing();
        createAgricultureAndFarmProduce();
        createGroceryAndDailyNeeds();
        createFoodAndRestaurants();
        createHealthcare();
        createFashion();
        createFurnitureAndHome();
        createToolsAndMachinery();
        createVehicles();

        System.out.println("Marketplace category initialization complete.");
    }

    // =========================================================
    // 1. CONSTRUCTION & FENCING
    // =========================================================

    private void createConstructionAndFencing() {

        createMainCategory(
                "Construction & Fencing",
                "construction-fencing",
                "Construction materials, fencing products and building supplies.",
                "🏗️",
                1,
                true,
                Arrays.asList(
                        "Fencing Stones",
                        "Cement",
                        "Sand",
                        "Bricks",
                        "Steel",
                        "Tiles",
                        "Aggregates",
                        "Building Materials"
                )
        );
    }

    // =========================================================
    // 2. AGRICULTURE & FARM PRODUCE
    // =========================================================

    private void createAgricultureAndFarmProduce() {

        createMainCategory(
                "Agriculture & Farm Produce",
                "agriculture-farm-produce",
                "Fresh agricultural products and farm produce from local sellers and farmers.",
                "🌾",
                2,
                true,
                Arrays.asList(
                        "Paddy",
                        "Groundnuts",
                        "Tomatoes",
                        "Onions",
                        "Chillies",
                        "Fruits",
                        "Vegetables",
                        "Pulses",
                        "Other Farm Produce"
                )
        );
    }

    // =========================================================
    // 3. GROCERY & DAILY NEEDS
    // =========================================================

    private void createGroceryAndDailyNeeds() {

        createMainCategory(
                "Grocery & Daily Needs",
                "grocery-daily-needs",
                "Everyday grocery, household and personal care products.",
                "🛒",
                3,
                true,
                Arrays.asList(
                        "Rice",
                        "Dal",
                        "Oil",
                        "Spices",
                        "Flour",
                        "Snacks",
                        "Beverages",
                        "Dairy",
                        "Household",
                        "Personal Care"
                )
        );
    }

    // =========================================================
    // 4. FOOD & RESTAURANTS
    // =========================================================

    private void createFoodAndRestaurants() {

        createMainCategory(
                "Food & Restaurants",
                "food-restaurants",
                "Local restaurants, meals, snacks, bakery products and beverages.",
                "🍽️",
                4,
                true,
                Arrays.asList(
                        "Breakfast",
                        "Meals",
                        "Biryani",
                        "Tiffins",
                        "Snacks",
                        "Bakery",
                        "Beverages"
                )
        );
    }

    // =========================================================
    // 5. HEALTHCARE
    // =========================================================

    private void createHealthcare() {

        createMainCategory(
                "Healthcare",
                "healthcare",
                "Healthcare products, personal care, wellness and pharmacy services.",
                "⚕️",
                5,
                true,
                Arrays.asList(
                        "Health Devices",
                        "First Aid",
                        "Personal Care",
                        "Baby Care",
                        "Elder Care",
                        "Wellness",
                        "Pharmacy"
                )
        );
    }

    // =========================================================
    // 6. FASHION
    // =========================================================

    private void createFashion() {

        createMainCategory(
                "Fashion",
                "fashion",
                "Women's clothing, men's clothing, kids' fashion, footwear, bags and accessories.",
                "👗",
                6,
                true,
                Arrays.asList(
                        "Men",
                        "Women",
                        "Kids",
                        "Dresses",
                        "Tops",
                        "T-Shirts",
                        "Shirts",
                        "Jeans",
                        "Pants & Bottoms",
                        "Skirts",
                        "Ethnic Wear",
                        "Western Wear",
                        "Traditional Wear",
                        "Outerwear",
                        "Activewear",
                        "Sportswear",
                        "Swimwear",
                        "Sleepwear",
                        "Footwear",
                        "Shoes",
                        "Sandals",
                        "Bags",
                        "Handbags",
                        "Backpacks",
                        "Watches",
                        "Jewelry",
                        "Accessories",
                        "Belts",
                        "Sunglasses",
                        "Wallets"
                )
        );
    }

    // =========================================================
    // 7. FURNITURE & HOME
    // =========================================================

    private void createFurnitureAndHome() {

        createMainCategory(
                "Furniture & Home",
                "furniture-home",
                "Furniture and products for homes, offices and living spaces.",
                "🛋️",
                7,
                true,
                Arrays.asList(
                        "Sofas",
                        "Beds",
                        "Tables",
                        "Chairs",
                        "Cupboards",
                        "Office Furniture",
                        "Home Furniture"
                )
        );
    }

    // =========================================================
    // 8. TOOLS & MACHINERY
    // =========================================================

    private void createToolsAndMachinery() {

        createMainCategory(
                "Tools & Machinery",
                "tools-machinery",
                "Construction, agricultural and industrial tools and machinery.",
                "🔧",
                8,
                true,
                Arrays.asList(
                        "Hand Tools",
                        "Power Tools",
                        "Agricultural Machinery",
                        "Construction Machinery",
                        "Pumps",
                        "Equipment"
                )
        );
    }

    // =========================================================
    // 9. VEHICLES
    // =========================================================

    private void createVehicles() {

        createMainCategory(
                "Vehicles",
                "vehicles",
                "Cars, bikes, tractors and commercial vehicles from local sellers.",
                "🚚",
                9,
                true,
                Arrays.asList(
                        "Cars",
                        "Bikes",
                        "Tractors",
                        "Commercial Vehicles",
                        "Other Vehicles"
                )
        );
    }

    // =========================================================
    // MAIN CATEGORY CREATION
    // =========================================================

    private void createMainCategory(
            String name,
            String slug,
            String description,
            String icon,
            int displayOrder,
            boolean featured,
            List<String> subcategories) {

        Category category = categoryRepository
                .findBySlug(slug)
                .orElse(null);

        if (category == null) {

            category = new Category();

            category.setId(null);
            category.setName(name);
            category.setSlug(slug);
            category.setDescription(description);
            category.setIcon(icon);

            /*
             * Image is intentionally left empty for now.
             * Add proper category images later.
             */
            category.setImage(null);

            /*
             * Main categories do not have a parent category.
             */
            category.setParentCategoryId(null);
            category.setParentCategoryName(null);

            category.setDisplayOrder(displayOrder);

            category.setActive(true);
            category.setFeatured(featured);
            category.setMarketplaceEnabled(true);

            category.setSubcategories(
                    new ArrayList<>(subcategories)
            );

            Instant now = Instant.now();

            category.setCreatedAt(now);
            category.setUpdatedAt(now);

            categoryRepository.save(category);

            System.out.println(
                    "Created marketplace category: " + name
            );

        } else {

            /*
             * Existing category is preserved.
             * Existing marketplace data is not overwritten.
             */
            System.out.println(
                    "Existing category preserved: " + name
            );
        }
    }
}
