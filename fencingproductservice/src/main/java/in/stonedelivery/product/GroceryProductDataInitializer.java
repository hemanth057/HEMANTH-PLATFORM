
package in.stonedelivery.product;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class GroceryProductDataInitializer implements CommandLineRunner {

    private static final String CATEGORY = "Grocery & Daily Needs";

    private final ProductRepository productRepository;

    public GroceryProductDataInitializer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    private record City(String name, String state, String code) {}

    private record Item(
            String name,
            String subcategory,
            String unit,
            double price,
            String image,
            String description) {}

    private static final List<City> CITIES = List.of(
        // ANDHRA PRADESH
        new City("Visakhapatnam", "Andhra Pradesh", "AP-VSKP"),
        new City("Vijayawada", "Andhra Pradesh", "AP-VJA"),
        new City("Guntur", "Andhra Pradesh", "AP-GNT"),
        new City("Tirupati", "Andhra Pradesh", "AP-TPT"),
        new City("Nellore", "Andhra Pradesh", "AP-NLR"),
        new City("Kurnool", "Andhra Pradesh", "AP-KNL"),
        new City("Rajahmundry", "Andhra Pradesh", "AP-RJY"),
        new City("Kakinada", "Andhra Pradesh", "AP-KKD"),
        new City("Anantapur", "Andhra Pradesh", "AP-ATP"),
        new City("Kadapa", "Andhra Pradesh", "AP-KDP"),
        new City("Eluru", "Andhra Pradesh", "AP-ELR"),
        new City("Ongole", "Andhra Pradesh", "AP-ONG"),
        new City("Srikakulam", "Andhra Pradesh", "AP-SKM"),
        new City("Vizianagaram", "Andhra Pradesh", "AP-VZM"),
        new City("Chittoor", "Andhra Pradesh", "AP-CTR"),
        new City("Machilipatnam", "Andhra Pradesh", "AP-MTM"),
        new City("Tenali", "Andhra Pradesh", "AP-TNL"),
        new City("Hindupur", "Andhra Pradesh", "AP-HDP"),
        new City("Proddatur", "Andhra Pradesh", "AP-PDR"),
        new City("Bhimavaram", "Andhra Pradesh", "AP-BVR"),

        // KARNATAKA
        new City("Bengaluru", "Karnataka", "KA-BLR"),
        new City("Mysuru", "Karnataka", "KA-MYS"),
        new City("Mangaluru", "Karnataka", "KA-MNG"),
        new City("Hubballi", "Karnataka", "KA-HBL"),
        new City("Dharwad", "Karnataka", "KA-DWD"),
        new City("Belagavi", "Karnataka", "KA-BGM"),
        new City("Kalaburagi", "Karnataka", "KA-KLB"),
        new City("Ballari", "Karnataka", "KA-BLRI"),
        new City("Davangere", "Karnataka", "KA-DVG"),
        new City("Shivamogga", "Karnataka", "KA-SMG"),
        new City("Tumakuru", "Karnataka", "KA-TMK"),
        new City("Udupi", "Karnataka", "KA-UDP"),
        new City("Hassan", "Karnataka", "KA-HSN"),
        new City("Chitradurga", "Karnataka", "KA-CTD"),
        new City("Raichur", "Karnataka", "KA-RCH"),
        new City("Bidar", "Karnataka", "KA-BDR"),
        new City("Kolar", "Karnataka", "KA-KLR"),
        new City("Mandya", "Karnataka", "KA-MDY"),
        new City("Chikkamagaluru", "Karnataka", "KA-CKM"),
        new City("Vijayapura", "Karnataka", "KA-VJP"),

        // TELANGANA
        new City("Hyderabad", "Telangana", "TS-HYD"),
        new City("Warangal", "Telangana", "TS-WGL"),
        new City("Karimnagar", "Telangana", "TS-KRM"),
        new City("Nizamabad", "Telangana", "TS-NZB"),
        new City("Khammam", "Telangana", "TS-KHM"),
        new City("Ramagundam", "Telangana", "TS-RGM"),
        new City("Mahbubnagar", "Telangana", "TS-MBN"),
        new City("Nalgonda", "Telangana", "TS-NLG"),
        new City("Adilabad", "Telangana", "TS-ADB"),
        new City("Suryapet", "Telangana", "TS-SYP"),
        new City("Siddipet", "Telangana", "TS-SDP"),
        new City("Miryalaguda", "Telangana", "TS-MRG"),
        new City("Mancherial", "Telangana", "TS-MCL"),
        new City("Jagtial", "Telangana", "TS-JGT"),
        new City("Kothagudem", "Telangana", "TS-KGM"),
        new City("Sangareddy", "Telangana", "TS-SGR"),
        new City("Medak", "Telangana", "TS-MDK"),
        new City("Vikarabad", "Telangana", "TS-VKB"),
        new City("Wanaparthy", "Telangana", "TS-WNP"),
        new City("Bhongir", "Telangana", "TS-BHG")
    );

    private static final List<Item> ITEMS = List.of(
        // RICE
        item("Sona Masoori Rice", "Rice", "5 kg", 340,
            "photo-1586201375761-83865001e31c"),
        item("Basmati Rice", "Rice", "1 kg", 125,
            "photo-1586201375761-83865001e31c"),
        item("Idli Rice", "Rice", "5 kg", 290,
            "photo-1586201375761-83865001e31c"),
        item("Brown Rice", "Rice", "1 kg", 110,
            "photo-1516684732162-798a0062be99"),

        // FLOUR
        item("Whole Wheat Atta", "Flour", "5 kg", 260,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Maida", "Flour", "1 kg", 55,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Ragi Flour", "Flour", "1 kg", 85,
            "photo-1574323347407-f5e1ad6d020b"),

        // PULSES
        item("Toor Dal", "Dal & Pulses", "1 kg", 165,
            "photo-1515543904379-3d757afe72e4"),
        item("Moong Dal", "Dal & Pulses", "1 kg", 135,
            "photo-1515543904379-3d757afe72e4"),
        item("Chana Dal", "Dal & Pulses", "1 kg", 95,
            "photo-1515543904379-3d757afe72e4"),
        item("Urad Dal", "Dal & Pulses", "1 kg", 145,
            "photo-1515543904379-3d757afe72e4"),
        item("Masoor Dal", "Dal & Pulses", "1 kg", 115,
            "photo-1515543904379-3d757afe72e4"),

        // OIL AND ESSENTIALS
        item("Sunflower Oil", "Cooking Oil", "1 litre", 145,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Groundnut Oil", "Cooking Oil", "1 litre", 185,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Coconut Oil", "Cooking Oil", "500 ml", 120,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Sugar", "Essentials", "1 kg", 48,
            "photo-1581441363689-1f3c3c414635"),
        item("Jaggery", "Essentials", "1 kg", 75,
            "photo-1581441363689-1f3c3c414635"),
        item("Iodised Salt", "Essentials", "1 kg", 25,
            "photo-1581441363689-1f3c3c414635"),

        // SPICES
        item("Turmeric Powder", "Spices", "200 g", 48,
            "photo-1596040033229-a9821ebd058d"),
        item("Red Chilli Powder", "Spices", "200 g", 65,
            "photo-1596040033229-a9821ebd058d"),
        item("Coriander Powder", "Spices", "200 g", 55,
            "photo-1596040033229-a9821ebd058d"),
        item("Cumin Seeds", "Spices", "100 g", 45,
            "photo-1596040033229-a9821ebd058d"),

        // VEGETABLES
        item("Fresh Tomatoes", "Vegetables", "1 kg", 35,
            "photo-1546094096-0df4bcaaa337"),
        item("Fresh Onions", "Vegetables", "1 kg", 40,
            "photo-1518977676601-b53f82aba655"),
        item("Fresh Potatoes", "Vegetables", "1 kg", 32,
            "photo-1518977676601-b53f82aba655"),
        item("Fresh Spinach", "Vegetables", "1 bunch", 25,
            "photo-1576045057995-568f588f82fb"),
        item("Fresh Carrots", "Vegetables", "1 kg", 55,
            "photo-1445282768818-728615cc910a"),
        item("Fresh Green Chillies", "Vegetables", "250 g", 25,
            "photo-1588252303782-cb80119abd6d"),

        // FRUITS
        item("Fresh Bananas", "Fruits", "1 dozen", 60,
            "photo-1571771894821-ce9b6c11b08e"),
        item("Fresh Apples", "Fruits", "1 kg", 160,
            "photo-1560806887-1e4cd0b6cbd6"),
        item("Fresh Oranges", "Fruits", "1 kg", 95,
            "photo-1547514701-42782101795e"),
        item("Fresh Grapes", "Fruits", "500 g", 70,
            "photo-1537640538966-79f369143f8f"),

        // DAIRY AND EGGS
        item("Fresh Milk", "Dairy", "1 litre", sixty(),
            "photo-1563636619-e9143da7973b"),
        item("Plain Curd", "Dairy", "500 g", 38,
            "photo-1488477181946-6428a0291777"),
        item("Paneer", "Dairy", "200 g", 90,
            "photo-1631452180519-c014fe946bc7"),
        item("Farm Eggs", "Eggs", "6 pieces", 48,
            "photo-1518569656558-1f25e69d93d7")
    );

    private static Item item(
            String name,
            String subcategory,
            String unit,
            double price,
            String photoId) {

        String image = "https://images.unsplash.com/" + photoId
                + "?auto=format&fit=crop&w=700&q=85";

        return new Item(
            name,
            subcategory,
            unit,
            price,
            image,
            name + " - HEMANTH grocery catalogue sample listing."
        );
    }

    private static double sixty() {
        return 60.0;
    }

    @Override
    public void run(String... args) {

        System.out.println("Starting HEMANTH grocery catalogue...");

        Set<String> existingSkus = new HashSet<>();

        productRepository.findAll().forEach(product -> {
            if (product.getSku() != null) {
                existingSkus.add(product.getSku());
            }
        });

        List<Product> newProducts = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (City city : CITIES) {
            for (int i = 0; i < ITEMS.size(); i++) {

                Item item = ITEMS.get(i);

                String sku = "HEM-GROC-"
                        + city.code()
                        + "-"
                        + String.format("%03d", i + 1);

                if (existingSkus.contains(sku)) {
                    continue;
                }

                Product product = new Product();

                product.setName(item.name());
                product.setDescription(item.description());
                product.setSize(item.unit());

                product.setSku(sku);
                product.setBrand("HEMANTH Grocery");
                product.setManufacturer("Local catalogue listing");
                product.setCountryOfOrigin("India");

                product.setCategory(CATEGORY);
                product.setSubcategory(item.subcategory());
                product.setProductType("GROCERY");
                product.setUnit(item.unit());

                product.setPrice(item.price());
                product.setMrp(Math.round(item.price() * 1.15 * 100.0) / 100.0);

                product.setStock(20);
                product.setMinimumOrder(1);
                product.setActive(true);
                product.setFeatured(i < 6);
                product.setDeliveryAvailable(true);

                product.setImages(List.of(item.image()));

                product.setSellerId("HEMANTH-DEMO-GROCERY");
                product.setSellerName("HEMANTH Demo Grocery Catalogue");
                product.setSellerType("DEMO");

                product.setCity(city.name());
                product.setState(city.state());
                product.setLocation(city.name() + ", " + city.state());
                product.setDeliveryArea(city.name());

                product.setSearchKeywords(List.of(
                    item.name(),
                    item.subcategory(),
                    "grocery",
                    "daily needs",
                    city.name(),
                    city.state()
                ));

                product.setCreatedAt(now);
                product.setUpdatedAt(now);

                newProducts.add(product);
                existingSkus.add(sku);
            }
        }

        if (!newProducts.isEmpty()) {
            productRepository.saveAll(newProducts);
        }

        System.out.println(
            "HEMANTH grocery catalogue complete. "
            + "New sample listings added: " + newProducts.size()
        );

        System.out.println(
            "Configured catalogue size: "
            + (CITIES.size() * ITEMS.size())
        );
    }
}
