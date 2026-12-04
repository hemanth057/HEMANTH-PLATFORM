
package in.stonedelivery.product;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class HomeLivingProductDataInitializer implements CommandLineRunner {

    private static final String CATEGORY = "Furniture & Home";

    private final ProductRepository productRepository;

    public HomeLivingProductDataInitializer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    private static class City {
        final String name;
        final String state;
        final String code;

        City(String name, String state, String code) {
            this.name = name;
            this.state = state;
            this.code = code;
        }
    }

    private static class Item {
        final String name, subcategory, brand, model;
        final String color, material, photoId;
        final double price;

        Item(String name, String subcategory, String brand, String model,
             String color, String material, double price, String photoId) {
            this.name = name;
            this.subcategory = subcategory;
            this.brand = brand;
            this.model = model;
            this.color = color;
            this.material = material;
            this.price = price;
            this.photoId = photoId;
        }
    }

    private static final List<City> CITIES = Arrays.asList(
        new City("Visakhapatnam", "Andhra Pradesh", "AP-VSKP"),
        new City("Vijayawada", "Andhra Pradesh", "AP-VJA"),
        new City("Guntur", "Andhra Pradesh", "AP-GNT"),
        new City("Tirupati", "Andhra Pradesh", "AP-TPT"),
        new City("Nellore", "Andhra Pradesh", "AP-NLR"),
        new City("Kurnool", "Andhra Pradesh", "AP-KNL"),
        new City("Rajahmundry", "Andhra Pradesh", "AP-RJY"),
        new City("Kakinada", "Andhra Pradesh", "AP-KKD"),
        new City("Bengaluru", "Karnataka", "KA-BLR"),
        new City("Mysuru", "Karnataka", "KA-MYS"),
        new City("Mangaluru", "Karnataka", "KA-MNG"),
        new City("Hubballi", "Karnataka", "KA-HBL"),
        new City("Belagavi", "Karnataka", "KA-BGM"),
        new City("Kalaburagi", "Karnataka", "KA-KLB"),
        new City("Davangere", "Karnataka", "KA-DVG"),
        new City("Tumakuru", "Karnataka", "KA-TMK"),
        new City("Hyderabad", "Telangana", "TS-HYD"),
        new City("Warangal", "Telangana", "TS-WGL"),
        new City("Karimnagar", "Telangana", "TS-KRM"),
        new City("Nizamabad", "Telangana", "TS-NZB"),
        new City("Chennai", "Tamil Nadu", "TN-CHN"),
        new City("Coimbatore", "Tamil Nadu", "TN-CBE"),
        new City("Madurai", "Tamil Nadu", "TN-MDU"),
        new City("Salem", "Tamil Nadu", "TN-SLM"),
        new City("Mumbai", "Maharashtra", "MH-MUM"),
        new City("Pune", "Maharashtra", "MH-PUN"),
        new City("Nagpur", "Maharashtra", "MH-NGP"),
        new City("Nashik", "Maharashtra", "MH-NSK"),
        new City("Kochi", "Kerala", "KL-KOC"),
        new City("Thiruvananthapuram", "Kerala", "KL-TVM"),
        new City("Kozhikode", "Kerala", "KL-CLT"),
        new City("Thrissur", "Kerala", "KL-TSR"),
        new City("Delhi", "Delhi", "DL-DEL"),
        new City("Jaipur", "Rajasthan", "RJ-JAI"),
        new City("Kolkata", "West Bengal", "WB-KOL"),
        new City("Ahmedabad", "Gujarat", "GJ-AHM"),
        new City("Surat", "Gujarat", "GJ-SRT"),
        new City("Lucknow", "Uttar Pradesh", "UP-LKO"),
        new City("Bhopal", "Madhya Pradesh", "MP-BHO"),
        new City("Bhubaneswar", "Odisha", "OD-BBI")
    );

    private static final List<Item> ITEMS = Arrays.asList(
        new Item("3-Seater Modern Fabric Sofa", "Living Room", "UrbanNest", "UN-SF3", "Grey", "Fabric", 28999, "photo-1555041469-a586c61ea9bc"),
        new Item("L-Shaped Sectional Sofa", "Living Room", "UrbanNest", "UN-LS1", "Beige", "Fabric", 45999, "photo-1505693416388-ac5ce068fe85"),
        new Item("Accent Lounge Chair", "Living Room", "UrbanNest", "UN-AC1", "Olive", "Velvet", 12999, "photo-1600210492486-724fe5c67fb0"),
        new Item("Wooden Coffee Table", "Living Room", "WoodCraft", "WC-CT1", "Walnut", "Engineered Wood", 4999, "photo-1499933374294-4584851497cc"),
        new Item("TV Entertainment Unit", "Living Room", "WoodCraft", "WC-TV1", "Oak", "Engineered Wood", 8999, "photo-1600210492486-724fe5c67fb0"),
        new Item("Modern Bookshelf 5 Tier", "Living Room", "WoodCraft", "WC-BS5", "Brown", "Engineered Wood", 5999, "photo-1594620302200-9a762244a156"),
        new Item("Queen Size Storage Bed", "Bedroom", "SleepWell Home", "SH-QB1", "Natural", "Solid Wood", 27999, "photo-1505693416388-ac5ce068fe85"),
        new Item("King Size Upholstered Bed", "Bedroom", "SleepWell Home", "SH-KB1", "Grey", "Fabric", 36999, "photo-1505693416388-ac5ce068fe85"),
        new Item("Orthopedic Memory Foam Mattress", "Bedroom", "SleepWell Home", "SH-MF1", "White", "Memory Foam", 11999, "photo-1631049307264-da0ec9d70304"),
        new Item("Bedside Table with Drawer", "Bedroom", "WoodCraft", "WC-BT1", "Walnut", "Engineered Wood", 2999, "photo-1505693416388-ac5ce068fe85"),
        new Item("6-Seater Dining Table Set", "Dining", "WoodCraft", "WC-DT6", "Brown", "Solid Wood", 24999, "photo-1600210492486-724fe5c67fb0"),
        new Item("4-Seater Dining Table Set", "Dining", "WoodCraft", "WC-DT4", "Oak", "Engineered Wood", 16999, "photo-1616486338812-3dadae4b4ace"),
        new Item("Ergonomic Office Chair", "Office Furniture", "WorkSpace", "WS-OC1", "Black", "Mesh", 6999, "photo-1580480055273-228ff5388ef8"),
        new Item("Height Adjustable Study Desk", "Office Furniture", "WorkSpace", "WS-SD1", "Oak", "Engineered Wood", 8999, "photo-1497366754035-f200968a6e72"),
        new Item("2-Door Wardrobe", "Bedroom", "WoodCraft", "WC-WD2", "White", "Engineered Wood", 14999, "photo-1556911220-bff31c812dba"),
        new Item("Blackout Window Curtains Pair", "Home Furnishing", "SoftWeave", "SW-BC1", "Charcoal", "Polyester", 1499, "photo-1570222094114-d054a817e56b"),
        new Item("Cotton Bedsheet Double", "Home Furnishing", "SoftWeave", "SW-BS1", "Blue", "Cotton", 999, "photo-1631679706909-1844bbd07221"),
        new Item("Decorative Cushion Set of 5", "Home Furnishing", "SoftWeave", "SW-CS5", "Multicolor", "Cotton", 799, "photo-1584100936595-c0654b55a2e2"),
        new Item("Area Rug 5x7 Feet", "Home Furnishing", "SoftWeave", "SW-RG5", "Beige", "Polypropylene", 2499, "photo-1600210492486-724fe5c67fb0"),
        new Item("Ceramic Table Lamp", "Lighting", "GlowHouse", "GH-TL1", "White", "Ceramic", 1299, "photo-1507473885765-e6ed057f782c"),
        new Item("Modern LED Ceiling Light", "Lighting", "GlowHouse", "GH-CL1", "White", "Metal", 2499, "photo-1507473885765-e6ed057f782c"),
        new Item("Decorative Wall Mirror", "Decor", "GlowHouse", "GH-WM1", "Gold", "Metal and Glass", 1999, "photo-1586023492125-27b2c045efd7"),
        new Item("Indoor Planter Set of 3", "Decor", "GreenCorner", "GC-PL3", "Terracotta", "Ceramic", 899, "photo-1485955900006-10f4d324d411"),
        new Item("Wall Art Canvas Set", "Decor", "ArtNest", "AN-WA3", "Multicolor", "Canvas", 1599, "photo-1579783902614-a3fb3927b6a5"),
        new Item("Air Purifier HEPA", "Home Appliances", "HomeEase", "HE-AP1", "White", "ABS Plastic", 8999, "photo-1585771724684-38269d6639fd"),
        new Item("Tower Fan 3 Speed", "Home Appliances", "HomeEase", "HE-TF3", "White", "ABS Plastic", 3499, "photo-1618941716939-553df3c6c278"),
        new Item("Robot Vacuum Cleaner", "Home Appliances", "HomeEase", "HE-RV1", "Black", "ABS Plastic", 14999, "photo-1558317374-067fb5f30001"),
        new Item("Mixer Grinder 750W", "Kitchen Appliances", "HomeEase", "HE-MG7", "White", "Stainless Steel", 2999, "photo-1570222094114-d054a817e56b"),
        new Item("Electric Kettle 1.5L", "Kitchen Appliances", "HomeEase", "HE-EK1", "Silver", "Stainless Steel", 1299, "photo-1608354580875-30bd4168b351"),
        new Item("Nonstick Cookware Set", "Kitchen & Dining", "KitchenPro", "KP-NC5", "Black", "Aluminium", 2499, "photo-1584990347449-a7c9640f7c5d"),
        new Item("Dinner Set 24 Pieces", "Kitchen & Dining", "KitchenPro", "KP-DS24", "White", "Ceramic", 1999, "photo-1603199506016-b9a594b593c0"),
        new Item("Storage Organizer Cabinet", "Storage", "WoodCraft", "WC-SO1", "White", "Engineered Wood", 3999, "photo-1616486338812-3dadae4b4ace")
    );

    @Override
    public void run(String... args) {

        System.out.println("Starting HEMANTH Home & Living catalogue...");

        List<City> catalogueCities = CITIES.stream()
                .filter(city -> List.of("Vijayawada", "Bengaluru", "Hyderabad")
                        .contains(city.name))
                .toList();

        // Reuse existing demo records by SKU so restarting the app
        // updates their category and image fields instead of skipping them.
        Map<String, Product> existingBySku = new HashMap<>();

        // Load only this initializer's records. findAll() materializes the
        // entire product collection and can exhaust the small Render heap.
        for (Product product : productRepository.findBySkuStartingWith("HEM-HOME-")) {
            if (product.getSku() != null) {
                existingBySku.put(product.getSku(), product);
            }
        }

        List<Product> productsToSave = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (City city : catalogueCities) {
            for (int i = 0; i < ITEMS.size(); i++) {

                Item item = ITEMS.get(i);
                String sku = "HEM-HOME-" + city.code + "-" +
                        String.format("%03d", i + 1);

                Product product = existingBySku.get(sku);

                if (product == null) {
                    product = new Product();
                    product.setCreatedAt(now);
                }

                product.setName(item.name);
                product.setDescription(
                    item.name +
                    " - HEMANTH Home & Living demo catalogue listing. " +
                    "Please confirm actual seller stock before accepting a live order."
                );
                product.setSku(sku);
                product.setBrand(item.brand);
                product.setManufacturer("Demo catalogue brand");
                product.setModelNumber(item.model);
                product.setCountryOfOrigin("India");

                // This exact value is used by category-catalog.html
                product.setCategory(CATEGORY);
                product.setSubcategory(item.subcategory);
                product.setProductType("HOME_LIVING");

                product.setUnit("1 piece");
                product.setColor(item.color);
                product.setMaterial(item.material);
                product.setPrice(item.price);
                product.setMrp(Math.round(item.price * 1.20 * 100.0) / 100.0);

                product.setStock(20);
                product.setMinimumOrder(1);
                product.setActive(true);
                product.setFeatured(i < 8);
                product.setDeliveryAvailable(true);

                String imageUrl =
                    "https://images.unsplash.com/" + item.photoId +
                    "?auto=format&fit=crop&w=1000&q=85";

                product.setImages(Arrays.asList(imageUrl));

                product.setSellerId("HEMANTH-DEMO-HOME");
                product.setSellerName("HEMANTH Demo Home & Living Catalogue");
                product.setSellerType("DEMO");

                product.setInventoryVerified(false);
                product.setInventorySource("DEMO_CATALOGUE_NOT_SELLER_VERIFIED");

                product.setCity(city.name);
                product.setState(city.state);
                product.setLocation(city.name + ", " + city.state);
                product.setDeliveryArea(city.name);

                product.setSearchKeywords(Arrays.asList(
                    item.name,
                    item.subcategory,
                    item.brand,
                    item.material,
                    "home",
                    "living",
                    "furniture",
                    "home decor",
                    city.name,
                    city.state
                ));

                product.setUpdatedAt(now);

                productsToSave.add(product);
            }
        }

        productRepository.saveAll(productsToSave);

        System.out.println(
            "Home & Living catalogue saved: " + productsToSave.size()
        );

        System.out.println(
            "Configured catalogue size: " +
            (catalogueCities.size() * ITEMS.size())
        );

        System.out.println(
            "Demo listings only. Seller stock is not verified."
        );
    }
}
