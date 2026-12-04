
package in.stonedelivery.product;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * HEMANTH Electronics demo catalogue.
 *
 * 24 electronics products x 60 cities = 1,440 catalogue listings.
 * Product photographs are hosted by Unsplash.
 *
 * IMPORTANT:
 * These are demo catalogue entries, not verified third-party
 * seller inventory or verified real-time stock.
 */
@Component
public class ElectronicsProductDataInitializer implements CommandLineRunner {

    private static final String CATEGORY = "Electronics";
    private static final String SELLER_ID = "HEMANTH-DEMO-ELECTRONICS";
    private static final String SELLER_NAME =
            "HEMANTH Demo Electronics Catalogue";

    private final ProductRepository productRepository;

    public ElectronicsProductDataInitializer(
            ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    private record City(
            String name,
            String state,
            String code) {
    }

    private record Item(
            String name,
            String subcategory,
            String brand,
            String model,
            String color,
            String warranty,
            double price,
            String photoId) {
    }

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

        // SMARTPHONES
        new Item(
            "5G Android Smartphone 128GB",
            "Smartphones", "HEMANTH Mobile", "HM-5G128",
            "Graphite", "1 year", 18999,
            "photo-1511709268805-4e2c0f6e7f1d"),

        new Item(
            "Android Smartphone 256GB",
            "Smartphones", "HEMANTH Mobile", "HM-256G",
            "Midnight Blue", "1 year", 24999,
            "photo-1511709268805-4e2c0f6e7f1d"),

        new Item(
            "Premium 5G Smartphone",
            "Smartphones", "HEMANTH Mobile", "HM-PRO5G",
            "Black", "1 year", 32999,
            "photo-1598327105666-5b89351aff97"),

        // LAPTOPS
        new Item(
            "Student Laptop 15.6 inch",
            "Laptops", "HEMANTH Computing", "HL-156",
            "Silver", "1 year", 42999,
            "photo-1496181133206-80ce9b88a853"),

        new Item(
            "Business Laptop 14 inch",
            "Laptops", "HEMANTH Computing", "HL-14B",
            "Silver", "1 year", 58999,
            "photo-1496181133206-80ce9b88a853"),

        new Item(
            "Gaming Laptop RTX Series",
            "Laptops", "HEMANTH Computing", "HL-GAME",
            "Black", "1 year", 89999,
            "photo-1603302576837-37561b2e2302"),

        // TELEVISIONS
        new Item(
            "4K UHD Smart LED TV 43 inch",
            "Televisions", "HEMANTH Vision", "HV-43UHD",
            "Black", "1 year", 28999,
            "photo-1593359677879-a4bb92f829d1"),

        new Item(
            "4K QLED Smart TV 55 inch",
            "Televisions", "HEMANTH Vision", "HV-55QLED",
            "Black", "1 year", 54999,
            "photo-1593784991095-a205069470b6"),

        new Item(
            "HD Ready Smart TV 32 inch",
            "Televisions", "HEMANTH Vision", "HV-32HD",
            "Black", "1 year", 14999,
            "photo-1567690187548-f07b1d7bf5a9"),

        // HEADPHONES AND AUDIO
        new Item(
            "Wireless Noise Cancelling Headphones",
            "Headphones", "HEMANTH Audio", "HA-NC01",
            "Black", "1 year", 4999,
            "photo-1505740420928-5e560c06d30e"),

        new Item(
            "Bluetooth Over-Ear Headphones",
            "Headphones", "HEMANTH Audio", "HA-BT02",
            "Black", "1 year", 2499,
            "photo-1505740420928-5e560c06d30e"),

        new Item(
            "True Wireless Earbuds",
            "Audio", "HEMANTH Audio", "HA-TWS1",
            "White", "1 year", 1799,
            "photo-1606220945770-b5b6c2c55bf1"),

        new Item(
            "Portable Bluetooth Speaker",
            "Speakers", "HEMANTH Audio", "HA-SPK1",
            "Blue", "1 year", 2299,
            "photo-1608043152269-423dbba4e7e1"),

        new Item(
            "Home Theatre Soundbar",
            "Audio", "HEMANTH Audio", "HA-SB40",
            "Black", "1 year", 7999,
            "photo-1545454675-3531b543be5d"),

        // CAMERAS
        new Item(
            "Mirrorless Digital Camera",
            "Cameras", "HEMANTH Imaging", "HI-MR1",
            "Black", "1 year", 64999,
            "photo-1516035069371-29a1b244cc32"),

        new Item(
            "Action Camera 4K",
            "Cameras", "HEMANTH Imaging", "HI-ACT4K",
            "Black", "1 year", 12999,
            "photo-1502920917128-1aa500764cbd"),

        // GAMING
        new Item(
            "Gaming Console Controller",
            "Gaming", "HEMANTH Play", "HP-GAME1",
            "Black", "1 year", 4999,
            "photo-1486572788966-cfd3df1f5b42"),

        new Item(
            "Mechanical Gaming Keyboard",
            "Computer Accessories", "HEMANTH Computing", "HC-KB1",
            "Black", "1 year", 2999,
            "photo-1587829741301-dc798b83add3"),

        new Item(
            "Wireless Optical Mouse",
            "Computer Accessories", "HEMANTH Computing", "HC-MS1",
            "Black", "1 year", 799,
            "photo-1527814050087-3793815479db"),

        // ACCESSORIES
        new Item(
            "USB-C Fast Charger 65W",
            "Mobile Accessories", "HEMANTH Mobile", "HM-CH65",
            "White", "6 months", 1499,
            "photo-1583394838336-acd977736f90"),

        new Item(
            "Smart Watch Fitness Edition",
            "Smart Watches", "HEMANTH Wearables", "HW-FIT1",
            "Black", "1 year", 3499,
            "photo-1523275335684-37898b6baf30"),

        // NETWORKING AND STORAGE
        new Item(
            "Wi-Fi 6 Dual Band Router",
            "Networking", "HEMANTH Network", "HN-WIFI6",
            "White", "1 year", 2799,
            "photo-1531297484001-80022131f5a1"),

        new Item(
            "1TB Portable SSD Storage",
            "Storage Devices", "HEMANTH Storage", "HS-SSD1T",
            "Black", "3 years", 6999,
            "photo-1597872200969-2b65d56bd16b"),

        // HOME APPLIANCES
        new Item(
            "Automatic Washing Machine 7kg",
            "Home Appliances", "HEMANTH HomeTech", "HHT-WM7",
            "White", "2 years", 24999,
            "photo-1626806787461-102c1bfaaea1")
    );

    @Override
    public void run(String... args) {

        // Check only this initializer's known demo SKUs. Loading every
        // product in the database at startup can exhaust the service heap.
        List<String> configuredSkus = new ArrayList<>();

        List<City> catalogueCities = CITIES.stream()
                .filter(city -> Set.of("Vijayawada", "Bengaluru", "Hyderabad")
                        .contains(city.name()))
                .toList();

        for (City city : catalogueCities) {
            for (int i = 0; i < ITEMS.size(); i++) {
                configuredSkus.add("HEM-ELEC-"
                        + city.code()
                        + "-"
                        + String.format("%03d", i + 1));
            }
        }

        Set<String> existingSkus = new HashSet<>();
        productRepository.findBySkuIn(configuredSkus).forEach(product -> {
            if (product.getSku() != null) {
                existingSkus.add(product.getSku());
            }
        });

        List<Product> newProducts = new ArrayList<>();

        LocalDateTime now = LocalDateTime.now();

        for (City city : catalogueCities) {

            for (int i = 0; i < ITEMS.size(); i++) {

                Item item = ITEMS.get(i);

                String sku = "HEM-ELEC-"
                        + city.code()
                        + "-"
                        + String.format("%03d", i + 1);

                // Do not insert the same demo SKU twice.
                if (existingSkus.contains(sku)) {
                    continue;
                }

                Product product = new Product();

                product.setName(item.name());

                product.setDescription(
                    item.name()
                    + " from the HEMANTH Electronics demo catalogue. "
                    + "Review product specifications and availability "
                    + "before placing an order."
                );

                product.setSku(sku);
                product.setBrand(item.brand());
                product.setManufacturer(item.brand());
                product.setModelNumber(item.model());

                product.setCategory(CATEGORY);
                product.setSubcategory(item.subcategory());
                product.setProductType(item.subcategory());

                product.setUnit("Piece");
                product.setColor(item.color());
                product.setWarranty(item.warranty());
                product.setCountryOfOrigin("India");

                product.setPrice(item.price());

                product.setMrp(
                    Math.round(item.price() * 1.15 * 100.0) / 100.0
                );

                // Demo stock only. Not verified seller inventory.
                product.setStock(20);
                product.setMinimumOrder(1);

                product.setActive(true);
                product.setFeatured(i < 8);

                product.setDeliveryAvailable(true);

                String imageUrl =
                    "https://images.unsplash.com/"
                    + item.photoId()
                    + "?auto=format&fit=crop&w=900&q=85";

                product.setImages(List.of(imageUrl));

                product.setSellerId(SELLER_ID);
                product.setSellerName(SELLER_NAME);
                product.setSellerType("DEMO");

                product.setCity(city.name());
                product.setState(city.state());

                product.setLocation(
                    city.name() + ", " + city.state()
                );

                product.setDeliveryArea(city.name());

                product.setSearchKeywords(
                    List.of(
                        item.name(),
                        item.subcategory(),
                        item.brand(),
                        "electronics",
                        city.name(),
                        city.state()
                    )
                );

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
            "HEMANTH Electronics demo catalogue initialization complete."
        );

        System.out.println(
            "New Electronics listings inserted: " + newProducts.size()
        );

        System.out.println(
            "Configured catalogue size: "
            + (catalogueCities.size() * ITEMS.size())
            + " ("
            + ITEMS.size()
            + " products x "
            + catalogueCities.size()
            + " cities)"
        );
    }
}
