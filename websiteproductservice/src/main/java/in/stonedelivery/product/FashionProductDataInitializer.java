package in.stonedelivery.product;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class FashionProductDataInitializer implements CommandLineRunner {

    private static final String CATEGORY = "Fashion";

    private final ProductRepository productRepository;

    public FashionProductDataInitializer(ProductRepository productRepository) {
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

    // Seeds the Fashion starter catalogue across the same 60-city structure as Grocery.
    // New records are appended to ITEMS so previously issued SKU numbers remain stable.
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

        // MEN - T-SHIRTS
        item("Men Classic Cotton T-Shirt", "Men", "1 piece", 499,
                "photo-1521572163474-6864f9cf17ab"),
        item("Men Premium Polo T-Shirt", "Men", "1 piece", 699,
                "photo-1586790170083-2f9ce186b2e5"),
        item("Men Oversized T-Shirt", "Men", "1 piece", 599,
                "photo-1503341504253-dff4815485f1"),
        item("Men Printed T-Shirt", "Men", "1 piece", 549,
                "photo-1523398002811-999ca8dec234"),

        // MEN - SHIRTS
        item("Men Casual Shirt", "Men", "1 piece", 999,
                "photo-1603252109303-2751441dd157"),
        item("Men Formal Shirt", "Men", "1 piece", 1199,
                "photo-1596755094514-f87e34085b2c"),
        item("Men Checked Shirt", "Men", "1 piece", 1099,
                "photo-1602810318383-e386cc2a3ccf"),
        item("Men Linen Shirt", "Men", "1 piece", 1299,
                "photo-1603252109303-2751441dd157"),

        // MEN - BOTTOMWEAR
        item("Men Slim Fit Jeans", "Men", "1 piece", 1499,
                "photo-1542272604-787c3835535d"),
        item("Men Chino Trousers", "Men", "1 piece", 1299,
                "photo-1473966968600-fa801b869a1a"),
        item("Men Track Pants", "Men", "1 piece", 899,
                "photo-1552902865-b72c031ac5ea"),
        item("Men Cotton Shorts", "Men", "1 piece", 599,
                "photo-1591195853828-11db59a44f6b"),

        // MEN - JACKETS
        item("Men Pullover Hoodie", "Men", "1 piece", 1399,
                "photo-1556821840-3a63f95609a7"),
        item("Men Denim Jacket", "Men", "1 piece", 1999,
                "photo-1551028719-00167b16eac5"),

        // WOMEN - DRESSES
        item("Women Floral Dress", "Women", "1 piece", 1599,
                "photo-1496747611176-843222e1e57c"),
        item("Women Party Dress", "Women", "1 piece", 1899,
                "photo-1539008835657-9e8e9680c956"),
        item("Women Casual Dress", "Women", "1 piece", 1299,
                "photo-1515886657613-9f3515b0c78f"),

        // WOMEN - TOPS
        item("Women Casual Top", "Women", "1 piece", 799,
                "photo-1483985988355-763728e1935b"),
        item("Women Designer Top", "Women", "1 piece", 999,
                "photo-1529139574466-a303027c1d8b"),
        item("Women Crop Top", "Women", "1 piece", 699,
                "photo-1509631179647-0177331693ae"),

        // WOMEN - ETHNIC
        item("Women Cotton Kurta", "Women", "1 piece", 999,
                "photo-1583391733956-6c78276477e8"),
        item("Women Anarkali Suit", "Women", "1 piece", 1899,
                "photo-1583391733956-6c78276477e8"),
        item("Women Printed Saree", "Women", "1 piece", 2199,
                "photo-1610030469983-98e550d6193c"),

        // WOMEN - BOTTOMWEAR
        item("Women Straight Fit Jeans", "Women", "1 piece", 1399,
                "photo-1541099649105-f69ad21f3246"),
        item("Women Cotton Leggings", "Women", "1 piece", 499,
                "photo-1506629905607-d9f4f6e5b8f0"),
        item("Women Palazzo Pants", "Women", "1 piece", 899,
                "photo-1509631179647-0177331693ae"),
        item("Women Yoga Leggings", "Women", "1 piece", 899,
                "photo-1517836357463-d25dfeac3438"),

        // WOMEN - JACKETS
        item("Women Denim Jacket", "Women", "1 piece", 1799,
                "photo-1543076447-215ad9ba6923"),
        item("Women Winter Jacket", "Women", "1 piece", 2199,
                "photo-1548126032-079a0fb0099d"),

        // KIDS
        item("Girls Party Dress", "Kids", "1 piece", 899,
                "photo-1519238263530-99bdd11df2ea"),
        item("Boys Cotton T-Shirt", "Kids", "1 piece", 399,
                "photo-1503919005314-30d93d07d823"),
        item("Kids Hooded Sweatshirt", "Kids", "1 piece", 799,
                "photo-1519457431-44ccd64a579b"),
        item("Kids Denim Jeans", "Kids", "1 piece", 899,
                "photo-1519238263530-99bdd11df2ea"),
        item("Kids Cotton Shorts", "Kids", "1 piece", 449,
                "photo-1503919005314-30d93d07d823"),
        item("Kids Ethnic Kurta Set", "Kids", "1 piece", 1099,
                "photo-1519238263530-99bdd11df2ea"),

        // FOOTWEAR
        item("Running Sports Shoes", "Footwear", "1 pair", 1999,
                "photo-1542291026-7eec264c27ff"),
        item("Casual Canvas Sneakers", "Footwear", "1 pair", 1599,
                "photo-1525966222134-fcfa99b8ae77"),
        item("Women Everyday Sandals", "Footwear", "1 pair", 999,
                "photo-1543163521-1bf539c55dd2"),
        item("Men Formal Shoes", "Footwear", "1 pair", 2299,
                "photo-1614252369475-531eca835a54"),

        // BAGS
        item("Everyday Backpack", "Bags", "1 piece", 1199,
                "photo-1553062407-98eeb64c6a62"),
        item("Women Handbag", "Bags", "1 piece", 1499,
                "photo-1584917865442-de89df76afd3"),

        // WATCHES AND ACCESSORIES
        item("Classic Analog Wrist Watch", "Watches", "1 piece", 1899,
                "photo-1524592094714-0f0654e20314"),
        item("UV Protection Sunglasses", "Accessories", "1 piece", 699,
                "photo-1511499767150-a48a237f0083"),
        item("Everyday Belt", "Accessories", "1 piece", 499,
                "photo-1624222247344-550fb8d4e1f8"),

        // ETHNIC WEAR - added starter products for traditional collections
        item("Women Embroidered Kurta Set", "Ethnic Wear", "1 set", 1799,
                "photo-1583391733956-6c78276477e8"),
        item("Women Festive Silk Saree", "Ethnic Wear", "1 piece", 2499,
                "photo-1610030469983-98e550d6193c"),
        item("Men Traditional Kurta Set", "Ethnic Wear", "1 set", 1699,
                "photo-1603252109303-2751441dd157"),
        item("Kids Festive Ethnic Set", "Ethnic Wear", "1 set", 1099,
                "photo-1519238263530-99bdd11df2ea"),

        // JEWELRY - necklace sets, earrings, bracelets and rings
        item("Gold Tone Necklace and Earring Set", "Jewelry", "1 set", 899,
                "photo-1704637397849-a2bc7d985958"),
        item("Pearl Drop Earrings", "Jewelry", "1 pair", 499,
                "photo-1617038220319-276d3cfab638"),
        item("Minimal Bracelet", "Jewelry", "1 piece", 399,
                "photo-1611652022419-a9419f74343d"),
        item("Classic Fashion Ring", "Jewelry", "1 piece", 599,
                "photo-1704637397849-a2bc7d985958"),

        // SPORTSWEAR - training, running and activewear
        item("Men Performance Tracksuit", "Sportswear", "1 set", 1899,
                "photo-1538805060514-97d9cc17730c"),
        item("Women Activewear Set", "Sportswear", "1 set", 1499,
                "photo-1517836357463-d25dfeac3438"),
        item("Lightweight Training T-Shirt", "Sportswear", "1 piece", 599,
                "photo-1523398002811-999ca8dec234"),
        item("Women's Yoga Leggings", "Sportswear", "1 piece", 899,
                "photo-1517836357463-d25dfeac3438"),

        // WESTERN WEAR - contemporary everyday outfits
        item("Women Western Jumpsuit", "Western Wear", "1 piece", 1799,
                "photo-1539109136881-3be0616acf4b"),
        item("Women Casual Blazer", "Western Wear", "1 piece", 1999,
                "photo-1483985988355-763728e1935b"),
        item("Men Casual Overshirt", "Western Wear", "1 piece", 1499,
                "photo-1603252109303-2751441dd157"),
        item("Women Everyday Western Top", "Western Wear", "1 piece", 799,
                "photo-1509631179647-0177331693ae"),

        // OCCASION AND FORMAL WEAR
        item("Women Sequin Party Dress", "Party Wear", "1 piece", 2299,
                "photo-1539008835657-9e8e9680c956"),
        item("Men Occasion Blazer", "Party Wear", "1 piece", 2499,
                "photo-1592878904946-b3cd8ae243d0"),
        item("Men Business Formal Jacket", "Formal Wear", "1 piece", 2799,
                "photo-1592878904946-b3cd8ae243d0"),
        item("Women Tailored Formal Outfit", "Formal Wear", "1 set", 2499,
                "photo-1529139574466-a303027c1d8b"),

        // NIGHTWEAR - relaxed clothing essentials
        item("Women Cotton Night Suit", "Nightwear", "1 set", 1199,
                "photo-1515886657613-9f3515b0c78f"),
        item("Men Lounge Wear Set", "Nightwear", "1 set", 999,
                "photo-1503341504253-dff4815485f1"),

        // INNERWEAR - basic clothing essentials
        item("Men Cotton Innerwear Vest Pack", "Innerwear", "1 pack", 499,
                "photo-1576566588028-4147f3842f27"),
        item("Women Everyday Cotton Basics Set", "Innerwear", "1 set", 599,
                "photo-1521572163474-6864f9cf17ab")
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
                name + " - HEMANTH Fashion catalogue listing."
        );
    }

    @Override
    public void run(String... args) {

        System.out.println("Starting HEMANTH Fashion catalogue...");

        Set<String> existingSkus = new HashSet<>();

        // Query only Fashion catalogue records; loading every product at
        // startup can exhaust the small Render instance heap.
        productRepository.findBySkuStartingWith("HEM-FASH-").forEach(product -> {
            if (product.getSku() != null) {
                existingSkus.add(product.getSku());
            }
        });

        List<City> catalogueCities = CITIES.stream()
                .filter(city -> Set.of("Vijayawada", "Bengaluru", "Hyderabad")
                        .contains(city.name()))
                .toList();

        List<Product> newProducts = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (City city : catalogueCities) {

            for (int i = 0; i < ITEMS.size(); i++) {

                Item item = ITEMS.get(i);

                String sku = "HEM-FASH-"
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
                product.setBrand("HEMANTH Fashion");
                product.setManufacturer("Fashion catalogue listing");
                product.setCountryOfOrigin("India");

                product.setCategory(CATEGORY);
                product.setSubcategory(item.subcategory());
                product.setProductType("FASHION");
                product.setUnit(item.unit());

                product.setPrice(item.price());
                product.setMrp(
                        Math.round(item.price() * 1.15 * 100.0) / 100.0
                );

                product.setStock(20);
                product.setMinimumOrder(1);
                product.setActive(true);
                product.setFeatured(i < 6);
                product.setDeliveryAvailable(true);

                product.setImages(List.of(item.image()));

                product.setSellerId("HEMANTH-DEMO-FASHION");
                product.setSellerName("HEMANTH Demo Fashion Catalogue");
                product.setSellerType("DEMO");

                product.setCity(city.name());
                product.setState(city.state());
                product.setLocation(city.name() + ", " + city.state());
                product.setDeliveryArea(city.name());

                product.setSearchKeywords(List.of(
                        item.name(),
                        item.subcategory(),
                        "fashion",
                        "clothing",
                        "apparel",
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
                "HEMANTH Fashion catalogue complete. "
                + "New listings added: " + newProducts.size()
        );

        System.out.println(
                "Configured Fashion catalogue size: "
                + (catalogueCities.size() * ITEMS.size())
        );
    }
}