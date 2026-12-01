package in.stonedelivery.product;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Adds clearly identified sample farmer lots without overwriting seller listings. */
@Component
public class AgricultureProductDataInitializer implements CommandLineRunner {
    private static final String CATEGORY = "Agriculture & Farm Produce";
    private final ProductRepository products;
    public AgricultureProductDataInitializer(ProductRepository products) { this.products = products; }

    private record Lot(String name, String subcategory, String unit, double price, int stock,
                       int minimumOrder, String image, String description, String seller, String city) {}

    private static final List<Lot> LOTS = List.of(
        new Lot("Paddy (Common Grade)", "Paddy", "quintal", 2450, 80, 1,
            "photo-1574323347407-f5e1ad6d020b", "Sample paddy lot. Indicative demo rate per quintal; confirm grade, moisture and final price with farmer.", "Demo Farmer — Guntur", "Guntur"),
        new Lot("Groundnuts (Dried)", "Groundnuts", "quintal", 6800, 35, 1,
            "photo-1601593768792-7d6b6b4a8a15", "Sample dried groundnut lot. Indicative demo rate per quintal; confirm variety and quality with farmer.", "Demo Farmer — Anantapur", "Anantapur"),
        new Lot("Brinjal (Fresh)", "Brinjal", "kg", 32, 500, 10,
            "photo-1604977042946-1eecc30f269e", "Fresh brinjal sample listing. Indicative demo rate per kg; harvest availability varies.", "Demo Farmer — Krishna", "Vijayawada"),
        new Lot("Onions (Medium)", "Onion", "kg", 28, 1000, 25,
            "photo-1518977676601-b53f82aba655", "Medium onions sample lot. Indicative demo rate per kg; confirm bag size and grade.", "Demo Farmer — Kurnool", "Kurnool"),
        new Lot("Potatoes (Table Grade)", "Potato", "kg", 24, 1000, 25,
            "photo-1518977676601-b53f82aba655", "Table potatoes sample lot. Indicative demo rate per kg; confirm grade and availability.", "Demo Farmer — Chittoor", "Chittoor"),
        new Lot("Tomatoes (Fresh)", "Tomato", "kg", 22, 800, 20,
            "photo-1546094096-0df4bcaaa337", "Fresh tomatoes sample lot. Indicative demo rate per kg; prices can change daily.", "Demo Farmer — Madanapalle", "Madanapalle"),
        new Lot("Maize (Yellow)", "Grains", "quintal", 2300, 60, 1,
            "photo-1551754655-cd27e38d2076", "Yellow maize sample lot. Indicative demo rate per quintal; confirm moisture and grade.", "Demo Farmer — Nizamabad", "Nizamabad"),
        new Lot("Red Chillies (Dry)", "Pulses", "quintal", 14500, 20, 1,
            "photo-1588252303782-cb80119abd6d", "Dry red chilli sample lot. Indicative demo rate per quintal; confirm variety and heat grade.", "Demo Farmer — Guntur", "Guntur"),
        new Lot("Turmeric Fingers", "Pulses", "quintal", 9500, 15, 1,
            "photo-1615485290382-441e4d049cb5", "Turmeric fingers sample lot. Indicative demo rate per quintal; confirm polish and quality.", "Demo Farmer — Nizamabad", "Nizamabad"),
        new Lot("Cotton (Raw)", "Cotton", "quintal", 7200, 30, 1,
            "photo-1594787318286-3d835c1d207f", "Raw cotton sample lot. Indicative demo rate per quintal; confirm staple and moisture.", "Demo Farmer — Adilabad", "Adilabad")
    );

    @Override public void run(String... args) {
        Set<String> skus = new HashSet<>();
        products.findAll().forEach(p -> { if (p.getSku() != null) skus.add(p.getSku()); });
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < LOTS.size(); i++) {
            Lot lot = LOTS.get(i);
            String sku = "HEM-AGRI-DEMO-" + String.format("%03d", i + 1);
            if (skus.contains(sku)) continue;
            Product p = new Product();
            p.setName(lot.name()); p.setDescription(lot.description()); p.setSku(sku);
            p.setCategory(CATEGORY); p.setSubcategory(lot.subcategory()); p.setProductType("AGRICULTURE");
            p.setUnit(lot.unit()); p.setSize(lot.unit()); p.setPrice(lot.price());
            p.setMrp(lot.price()); p.setStock(lot.stock()); p.setMinimumOrder(lot.minimumOrder());
            p.setActive(true); p.setDeliveryAvailable(true); p.setImages(List.of("https://images.unsplash.com/" + lot.image() + "?auto=format&fit=crop&w=800&q=80"));
            p.setSellerId("HEMANTH-AGRI-DEMO"); p.setSellerName(lot.seller()); p.setSellerType("DEMO");
            p.setCity(lot.city()); p.setState("Andhra Pradesh"); p.setLocation(lot.city() + ", Andhra Pradesh");
            p.setSearchKeywords(List.of(lot.name(), lot.subcategory(), "farmer", "farm produce", lot.city()));
            p.setCreatedAt(now); p.setUpdatedAt(now); products.save(p); skus.add(sku);
        }
        System.out.println("Agriculture demo catalogue initialized (indicative sample lots only).");
    }
}