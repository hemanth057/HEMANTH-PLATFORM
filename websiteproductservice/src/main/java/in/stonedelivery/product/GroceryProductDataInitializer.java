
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
            "photo-1518569656558-1f25e69d93d7"),
        item("Regular Sona Masoori Rice", "Rice", "500 g", 38,
            "photo-1586201375761-83865001e31c"),
        item("Regular Sona Masoori Rice", "Rice", "1 kg", 72,
            "photo-1586201375761-83865001e31c"),
        item("Regular Sona Masoori Rice", "Rice", "2 kg", 140,
            "photo-1586201375761-83865001e31c"),
        item("Regular Sona Masoori Rice", "Rice", "5 kg", 340,
            "photo-1586201375761-83865001e31c"),
        item("Regular Sona Masoori Rice", "Rice", "10 kg", 660,
            "photo-1586201375761-83865001e31c"),
        item("Premium Sona Masoori Rice", "Rice", "500 g", 41,
            "photo-1586201375761-83865001e31c"),
        item("Premium Sona Masoori Rice", "Rice", "1 kg", 78,
            "photo-1586201375761-83865001e31c"),
        item("Premium Sona Masoori Rice", "Rice", "2 kg", 151,
            "photo-1586201375761-83865001e31c"),
        item("Premium Sona Masoori Rice", "Rice", "5 kg", 367,
            "photo-1586201375761-83865001e31c"),
        item("Premium Sona Masoori Rice", "Rice", "10 kg", 713,
            "photo-1586201375761-83865001e31c"),
        item("Regular Basmati Rice", "Rice", "500 g", 70,
            "photo-1586201375761-83865001e31c"),
        item("Regular Basmati Rice", "Rice", "1 kg", 125,
            "photo-1586201375761-83865001e31c"),
        item("Regular Basmati Rice", "Rice", "2 kg", 245,
            "photo-1586201375761-83865001e31c"),
        item("Regular Basmati Rice", "Rice", "5 kg", 590,
            "photo-1586201375761-83865001e31c"),
        item("Regular Basmati Rice", "Rice", "10 kg", 1150,
            "photo-1586201375761-83865001e31c"),
        item("Premium Basmati Rice", "Rice", "500 g", 76,
            "photo-1586201375761-83865001e31c"),
        item("Premium Basmati Rice", "Rice", "1 kg", 135,
            "photo-1586201375761-83865001e31c"),
        item("Premium Basmati Rice", "Rice", "2 kg", 265,
            "photo-1586201375761-83865001e31c"),
        item("Premium Basmati Rice", "Rice", "5 kg", 637,
            "photo-1586201375761-83865001e31c"),
        item("Premium Basmati Rice", "Rice", "10 kg", 1242,
            "photo-1586201375761-83865001e31c"),
        item("Regular Wheat Atta", "Flour", "500 g", 32,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Regular Wheat Atta", "Flour", "1 kg", 55,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Regular Wheat Atta", "Flour", "2 kg", 105,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Regular Wheat Atta", "Flour", "5 kg", 260,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Regular Wheat Atta", "Flour", "10 kg", 510,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Premium Wheat Atta", "Flour", "500 g", 35,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Premium Wheat Atta", "Flour", "1 kg", 59,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Premium Wheat Atta", "Flour", "2 kg", 113,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Premium Wheat Atta", "Flour", "5 kg", 281,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Premium Wheat Atta", "Flour", "10 kg", 551,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Regular Toor Dal", "Dal & Pulses", "250 g", 45,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Toor Dal", "Dal & Pulses", "500 g", 85,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Toor Dal", "Dal & Pulses", "1 kg", 165,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Toor Dal", "Dal & Pulses", "2 kg", 325,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Toor Dal", "Dal & Pulses", "5 kg", 800,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Toor Dal", "Dal & Pulses", "250 g", 49,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Toor Dal", "Dal & Pulses", "500 g", 92,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Toor Dal", "Dal & Pulses", "1 kg", 178,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Toor Dal", "Dal & Pulses", "2 kg", 351,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Toor Dal", "Dal & Pulses", "5 kg", 864,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Moong Dal", "Dal & Pulses", "250 g", 38,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Moong Dal", "Dal & Pulses", "500 g", 70,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Moong Dal", "Dal & Pulses", "1 kg", 135,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Moong Dal", "Dal & Pulses", "2 kg", 265,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Moong Dal", "Dal & Pulses", "5 kg", 650,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Moong Dal", "Dal & Pulses", "250 g", 41,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Moong Dal", "Dal & Pulses", "500 g", 76,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Moong Dal", "Dal & Pulses", "1 kg", 146,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Moong Dal", "Dal & Pulses", "2 kg", 286,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Moong Dal", "Dal & Pulses", "5 kg", 702,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Chana Dal", "Dal & Pulses", "250 g", 28,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Chana Dal", "Dal & Pulses", "500 g", 50,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Chana Dal", "Dal & Pulses", "1 kg", 95,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Chana Dal", "Dal & Pulses", "2 kg", 185,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Chana Dal", "Dal & Pulses", "5 kg", 450,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Chana Dal", "Dal & Pulses", "250 g", 30,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Chana Dal", "Dal & Pulses", "500 g", 54,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Chana Dal", "Dal & Pulses", "1 kg", 103,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Chana Dal", "Dal & Pulses", "2 kg", 200,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Chana Dal", "Dal & Pulses", "5 kg", 486,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Urad Dal", "Dal & Pulses", "250 g", 40,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Urad Dal", "Dal & Pulses", "500 g", 75,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Urad Dal", "Dal & Pulses", "1 kg", 145,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Urad Dal", "Dal & Pulses", "2 kg", 285,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Urad Dal", "Dal & Pulses", "5 kg", 700,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Urad Dal", "Dal & Pulses", "250 g", 43,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Urad Dal", "Dal & Pulses", "500 g", 81,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Urad Dal", "Dal & Pulses", "1 kg", 157,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Urad Dal", "Dal & Pulses", "2 kg", 308,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Urad Dal", "Dal & Pulses", "5 kg", 756,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Masoor Dal", "Dal & Pulses", "250 g", 32,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Masoor Dal", "Dal & Pulses", "500 g", 60,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Masoor Dal", "Dal & Pulses", "1 kg", 115,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Masoor Dal", "Dal & Pulses", "2 kg", 225,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Masoor Dal", "Dal & Pulses", "5 kg", 550,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Masoor Dal", "Dal & Pulses", "250 g", 35,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Masoor Dal", "Dal & Pulses", "500 g", 65,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Masoor Dal", "Dal & Pulses", "1 kg", 124,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Masoor Dal", "Dal & Pulses", "2 kg", 243,
            "photo-1515543904379-3d757afe72e4"),
        item("Premium Masoor Dal", "Dal & Pulses", "5 kg", 594,
            "photo-1515543904379-3d757afe72e4"),
        item("Regular Sunflower Oil", "Cooking Oil", "250 ml", 42,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Regular Sunflower Oil", "Cooking Oil", "500 ml", 78,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Regular Sunflower Oil", "Cooking Oil", "1 litre", 145,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Regular Sunflower Oil", "Cooking Oil", "2 litre", 285,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Regular Sunflower Oil", "Cooking Oil", "5 litre", 700,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Premium Sunflower Oil", "Cooking Oil", "250 ml", 45,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Premium Sunflower Oil", "Cooking Oil", "500 ml", 84,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Premium Sunflower Oil", "Cooking Oil", "1 litre", 157,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Premium Sunflower Oil", "Cooking Oil", "2 litre", 308,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Premium Sunflower Oil", "Cooking Oil", "5 litre", 756,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Regular Groundnut Oil", "Cooking Oil", "250 ml", 52,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Regular Groundnut Oil", "Cooking Oil", "500 ml", 98,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Regular Groundnut Oil", "Cooking Oil", "1 litre", 185,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Regular Groundnut Oil", "Cooking Oil", "2 litre", 365,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Regular Groundnut Oil", "Cooking Oil", "5 litre", 900,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Premium Groundnut Oil", "Cooking Oil", "250 ml", 56,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Premium Groundnut Oil", "Cooking Oil", "500 ml", 106,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Premium Groundnut Oil", "Cooking Oil", "1 litre", 200,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Premium Groundnut Oil", "Cooking Oil", "2 litre", 394,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Premium Groundnut Oil", "Cooking Oil", "5 litre", 972,
            "photo-1474979266404-7eaacbcd87c5"),
        item("Regular Sugar", "Essentials", "250 g", 14,
            "photo-1581441363689-1f3c3c414635"),
        item("Regular Sugar", "Essentials", "500 g", 25,
            "photo-1581441363689-1f3c3c414635"),
        item("Regular Sugar", "Essentials", "1 kg", 48,
            "photo-1581441363689-1f3c3c414635"),
        item("Regular Sugar", "Essentials", "2 kg", 95,
            "photo-1581441363689-1f3c3c414635"),
        item("Regular Sugar", "Essentials", "5 kg", 230,
            "photo-1581441363689-1f3c3c414635"),
        item("Premium Sugar", "Essentials", "250 g", 15,
            "photo-1581441363689-1f3c3c414635"),
        item("Premium Sugar", "Essentials", "500 g", 27,
            "photo-1581441363689-1f3c3c414635"),
        item("Premium Sugar", "Essentials", "1 kg", 52,
            "photo-1581441363689-1f3c3c414635"),
        item("Premium Sugar", "Essentials", "2 kg", 103,
            "photo-1581441363689-1f3c3c414635"),
        item("Premium Sugar", "Essentials", "5 kg", 248,
            "photo-1581441363689-1f3c3c414635"),
        item("Regular Iodised Salt", "Essentials", "200 g", 8,
            "photo-1581441363689-1f3c3c414635"),
        item("Regular Iodised Salt", "Essentials", "500 g", 14,
            "photo-1581441363689-1f3c3c414635"),
        item("Regular Iodised Salt", "Essentials", "1 kg", 25,
            "photo-1581441363689-1f3c3c414635"),
        item("Regular Iodised Salt", "Essentials", "2 kg", 48,
            "photo-1581441363689-1f3c3c414635"),
        item("Regular Iodised Salt", "Essentials", "5 kg", 115,
            "photo-1581441363689-1f3c3c414635"),
        item("Premium Iodised Salt", "Essentials", "200 g", 9,
            "photo-1581441363689-1f3c3c414635"),
        item("Premium Iodised Salt", "Essentials", "500 g", 15,
            "photo-1581441363689-1f3c3c414635"),
        item("Premium Iodised Salt", "Essentials", "1 kg", 27,
            "photo-1581441363689-1f3c3c414635"),
        item("Premium Iodised Salt", "Essentials", "2 kg", 52,
            "photo-1581441363689-1f3c3c414635"),
        item("Premium Iodised Salt", "Essentials", "5 kg", 124,
            "photo-1581441363689-1f3c3c414635"),
        item("Regular Turmeric Powder", "Spices", "50 g", 18,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Turmeric Powder", "Spices", "100 g", 28,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Turmeric Powder", "Spices", "200 g", 48,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Turmeric Powder", "Spices", "500 g", 110,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Turmeric Powder", "Spices", "1 kg", 210,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Turmeric Powder", "Spices", "50 g", 19,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Turmeric Powder", "Spices", "100 g", 30,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Turmeric Powder", "Spices", "200 g", 52,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Turmeric Powder", "Spices", "500 g", 119,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Turmeric Powder", "Spices", "1 kg", 227,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Red Chilli Powder", "Spices", "50 g", 22,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Red Chilli Powder", "Spices", "100 g", 38,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Red Chilli Powder", "Spices", "200 g", 65,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Red Chilli Powder", "Spices", "500 g", 155,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Red Chilli Powder", "Spices", "1 kg", 300,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Red Chilli Powder", "Spices", "50 g", 24,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Red Chilli Powder", "Spices", "100 g", 41,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Red Chilli Powder", "Spices", "200 g", 70,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Red Chilli Powder", "Spices", "500 g", 167,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Red Chilli Powder", "Spices", "1 kg", 324,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Coriander Powder", "Spices", "50 g", 18,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Coriander Powder", "Spices", "100 g", 32,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Coriander Powder", "Spices", "200 g", 55,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Coriander Powder", "Spices", "500 g", 130,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Coriander Powder", "Spices", "1 kg", 250,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Coriander Powder", "Spices", "50 g", 19,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Coriander Powder", "Spices", "100 g", 35,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Coriander Powder", "Spices", "200 g", 59,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Coriander Powder", "Spices", "500 g", 140,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Coriander Powder", "Spices", "1 kg", 270,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Cumin Seeds", "Spices", "25 g", 14,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Cumin Seeds", "Spices", "50 g", 25,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Cumin Seeds", "Spices", "100 g", 45,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Cumin Seeds", "Spices", "250 g", 105,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Cumin Seeds", "Spices", "500 g", 205,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Cumin Seeds", "Spices", "25 g", 15,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Cumin Seeds", "Spices", "50 g", 27,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Cumin Seeds", "Spices", "100 g", 49,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Cumin Seeds", "Spices", "250 g", 113,
            "photo-1596040033229-a9821ebd058d"),
        item("Premium Cumin Seeds", "Spices", "500 g", 221,
            "photo-1596040033229-a9821ebd058d"),
        item("Regular Tomatoes", "Vegetables", "250 g", 12,
            "photo-1546094096-0df4bcaaa337"),
        item("Regular Tomatoes", "Vegetables", "500 g", 20,
            "photo-1546094096-0df4bcaaa337"),
        item("Regular Tomatoes", "Vegetables", "1 kg", 35,
            "photo-1546094096-0df4bcaaa337"),
        item("Regular Tomatoes", "Vegetables", "2 kg", 68,
            "photo-1546094096-0df4bcaaa337"),
        item("Regular Tomatoes", "Vegetables", "5 kg", 160,
            "photo-1546094096-0df4bcaaa337"),
        item("Premium Tomatoes", "Vegetables", "250 g", 13,
            "photo-1546094096-0df4bcaaa337"),
        item("Premium Tomatoes", "Vegetables", "500 g", 22,
            "photo-1546094096-0df4bcaaa337"),
        item("Premium Tomatoes", "Vegetables", "1 kg", 38,
            "photo-1546094096-0df4bcaaa337"),
        item("Premium Tomatoes", "Vegetables", "2 kg", 73,
            "photo-1546094096-0df4bcaaa337"),
        item("Premium Tomatoes", "Vegetables", "5 kg", 173,
            "photo-1546094096-0df4bcaaa337"),
        item("Regular Onions", "Vegetables", "250 g", 14,
            "photo-1518977676601-b53f82aba655"),
        item("Regular Onions", "Vegetables", "500 g", 22,
            "photo-1518977676601-b53f82aba655"),
        item("Regular Onions", "Vegetables", "1 kg", 40,
            "photo-1518977676601-b53f82aba655"),
        item("Regular Onions", "Vegetables", "2 kg", 78,
            "photo-1518977676601-b53f82aba655"),
        item("Regular Onions", "Vegetables", "5 kg", 190,
            "photo-1518977676601-b53f82aba655"),
        item("Premium Onions", "Vegetables", "250 g", 15,
            "photo-1518977676601-b53f82aba655"),
        item("Premium Onions", "Vegetables", "500 g", 24,
            "photo-1518977676601-b53f82aba655"),
        item("Premium Onions", "Vegetables", "1 kg", 43,
            "photo-1518977676601-b53f82aba655"),
        item("Premium Onions", "Vegetables", "2 kg", 84,
            "photo-1518977676601-b53f82aba655"),
        item("Premium Onions", "Vegetables", "5 kg", 205,
            "photo-1518977676601-b53f82aba655"),
        item("Regular Potatoes", "Vegetables", "250 g", 10,
            "photo-1518977676601-b53f82aba655"),
        item("Regular Potatoes", "Vegetables", "500 g", 18,
            "photo-1518977676601-b53f82aba655"),
        item("Regular Potatoes", "Vegetables", "1 kg", 32,
            "photo-1518977676601-b53f82aba655"),
        item("Regular Potatoes", "Vegetables", "2 kg", 62,
            "photo-1518977676601-b53f82aba655"),
        item("Regular Potatoes", "Vegetables", "5 kg", 150,
            "photo-1518977676601-b53f82aba655"),
        item("Premium Potatoes", "Vegetables", "250 g", 11,
            "photo-1518977676601-b53f82aba655"),
        item("Premium Potatoes", "Vegetables", "500 g", 19,
            "photo-1518977676601-b53f82aba655"),
        item("Premium Potatoes", "Vegetables", "1 kg", 35,
            "photo-1518977676601-b53f82aba655"),
        item("Premium Potatoes", "Vegetables", "2 kg", 67,
            "photo-1518977676601-b53f82aba655"),
        item("Premium Potatoes", "Vegetables", "5 kg", 162,
            "photo-1518977676601-b53f82aba655"),
        item("Regular Carrots", "Vegetables", "250 g", 18,
            "photo-1445282768818-728615cc910a"),
        item("Regular Carrots", "Vegetables", "500 g", 30,
            "photo-1445282768818-728615cc910a"),
        item("Regular Carrots", "Vegetables", "1 kg", 55,
            "photo-1445282768818-728615cc910a"),
        item("Regular Carrots", "Vegetables", "2 kg", 105,
            "photo-1445282768818-728615cc910a"),
        item("Regular Carrots", "Vegetables", "5 kg", 250,
            "photo-1445282768818-728615cc910a"),
        item("Premium Carrots", "Vegetables", "250 g", 19,
            "photo-1445282768818-728615cc910a"),
        item("Premium Carrots", "Vegetables", "500 g", 32,
            "photo-1445282768818-728615cc910a"),
        item("Premium Carrots", "Vegetables", "1 kg", 59,
            "photo-1445282768818-728615cc910a"),
        item("Premium Carrots", "Vegetables", "2 kg", 113,
            "photo-1445282768818-728615cc910a"),
        item("Premium Carrots", "Vegetables", "5 kg", 270,
            "photo-1445282768818-728615cc910a"),
        item("Regular Bananas", "Fruits", "4 pieces", 25,
            "photo-1571771894821-ce9b6c11b08e"),
        item("Regular Bananas", "Fruits", "6 pieces", 38,
            "photo-1571771894821-ce9b6c11b08e"),
        item("Regular Bananas", "Fruits", "1 dozen", 60,
            "photo-1571771894821-ce9b6c11b08e"),
        item("Regular Bananas", "Fruits", "2 dozen", 115,
            "photo-1571771894821-ce9b6c11b08e"),
        item("Regular Bananas", "Fruits", "3 dozen", 170,
            "photo-1571771894821-ce9b6c11b08e"),
        item("Premium Bananas", "Fruits", "4 pieces", 27,
            "photo-1571771894821-ce9b6c11b08e"),
        item("Premium Bananas", "Fruits", "6 pieces", 41,
            "photo-1571771894821-ce9b6c11b08e"),
        item("Premium Bananas", "Fruits", "1 dozen", 65,
            "photo-1571771894821-ce9b6c11b08e"),
        item("Premium Bananas", "Fruits", "2 dozen", 124,
            "photo-1571771894821-ce9b6c11b08e"),
        item("Premium Bananas", "Fruits", "3 dozen", 184,
            "photo-1571771894821-ce9b6c11b08e"),
        item("Regular Apples", "Fruits", "250 g", 45,
            "photo-1560806887-1e4cd0b6cbd6"),
        item("Regular Apples", "Fruits", "500 g", 85,
            "photo-1560806887-1e4cd0b6cbd6"),
        item("Regular Apples", "Fruits", "1 kg", 160,
            "photo-1560806887-1e4cd0b6cbd6"),
        item("Regular Apples", "Fruits", "2 kg", 315,
            "photo-1560806887-1e4cd0b6cbd6"),
        item("Regular Apples", "Fruits", "5 kg", 780,
            "photo-1560806887-1e4cd0b6cbd6"),
        item("Premium Apples", "Fruits", "250 g", 49,
            "photo-1560806887-1e4cd0b6cbd6"),
        item("Premium Apples", "Fruits", "500 g", 92,
            "photo-1560806887-1e4cd0b6cbd6"),
        item("Premium Apples", "Fruits", "1 kg", 173,
            "photo-1560806887-1e4cd0b6cbd6"),
        item("Premium Apples", "Fruits", "2 kg", 340,
            "photo-1560806887-1e4cd0b6cbd6"),
        item("Premium Apples", "Fruits", "5 kg", 842,
            "photo-1560806887-1e4cd0b6cbd6"),
        item("Regular Oranges", "Fruits", "250 g", 28,
            "photo-1547514701-42782101795e"),
        item("Regular Oranges", "Fruits", "500 g", 50,
            "photo-1547514701-42782101795e"),
        item("Regular Oranges", "Fruits", "1 kg", 95,
            "photo-1547514701-42782101795e"),
        item("Regular Oranges", "Fruits", "2 kg", 185,
            "photo-1547514701-42782101795e"),
        item("Regular Oranges", "Fruits", "5 kg", 450,
            "photo-1547514701-42782101795e"),
        item("Premium Oranges", "Fruits", "250 g", 30,
            "photo-1547514701-42782101795e"),
        item("Premium Oranges", "Fruits", "500 g", 54,
            "photo-1547514701-42782101795e"),
        item("Premium Oranges", "Fruits", "1 kg", 103,
            "photo-1547514701-42782101795e"),
        item("Premium Oranges", "Fruits", "2 kg", 200,
            "photo-1547514701-42782101795e"),
        item("Premium Oranges", "Fruits", "5 kg", 486,
            "photo-1547514701-42782101795e"),
        item("Regular Grapes", "Fruits", "250 g", 38,
            "photo-1537640538966-79f369143f8f"),
        item("Regular Grapes", "Fruits", "500 g", 70,
            "photo-1537640538966-79f369143f8f"),
        item("Regular Grapes", "Fruits", "1 kg", 130,
            "photo-1537640538966-79f369143f8f"),
        item("Regular Grapes", "Fruits", "2 kg", 255,
            "photo-1537640538966-79f369143f8f"),
        item("Regular Grapes", "Fruits", "5 kg", 620,
            "photo-1537640538966-79f369143f8f"),
        item("Premium Grapes", "Fruits", "250 g", 41,
            "photo-1537640538966-79f369143f8f"),
        item("Premium Grapes", "Fruits", "500 g", 76,
            "photo-1537640538966-79f369143f8f"),
        item("Premium Grapes", "Fruits", "1 kg", 140,
            "photo-1537640538966-79f369143f8f"),
        item("Premium Grapes", "Fruits", "2 kg", 275,
            "photo-1537640538966-79f369143f8f"),
        item("Premium Grapes", "Fruits", "5 kg", 670,
            "photo-1537640538966-79f369143f8f"),
        item("Regular Milk", "Dairy", "200 ml", 14,
            "photo-1563636619-e9143da7973b"),
        item("Regular Milk", "Dairy", "500 ml", 30,
            "photo-1563636619-e9143da7973b"),
        item("Regular Milk", "Dairy", "1 litre", 60,
            "photo-1563636619-e9143da7973b"),
        item("Regular Milk", "Dairy", "2 litre", 118,
            "photo-1563636619-e9143da7973b"),
        item("Regular Milk", "Dairy", "5 litre", 290,
            "photo-1563636619-e9143da7973b"),
        item("Premium Milk", "Dairy", "200 ml", 15,
            "photo-1563636619-e9143da7973b"),
        item("Premium Milk", "Dairy", "500 ml", 32,
            "photo-1563636619-e9143da7973b"),
        item("Premium Milk", "Dairy", "1 litre", 65,
            "photo-1563636619-e9143da7973b"),
        item("Premium Milk", "Dairy", "2 litre", 127,
            "photo-1563636619-e9143da7973b"),
        item("Premium Milk", "Dairy", "5 litre", 313,
            "photo-1563636619-e9143da7973b"),
        item("Regular Curd", "Dairy", "100 g", 10,
            "photo-1488477181946-6428a0291777"),
        item("Regular Curd", "Dairy", "200 g", 18,
            "photo-1488477181946-6428a0291777"),
        item("Regular Curd", "Dairy", "500 g", 38,
            "photo-1488477181946-6428a0291777"),
        item("Regular Curd", "Dairy", "1 kg", 72,
            "photo-1488477181946-6428a0291777"),
        item("Regular Curd", "Dairy", "2 kg", 140,
            "photo-1488477181946-6428a0291777"),
        item("Premium Curd", "Dairy", "100 g", 11,
            "photo-1488477181946-6428a0291777"),
        item("Premium Curd", "Dairy", "200 g", 19,
            "photo-1488477181946-6428a0291777"),
        item("Premium Curd", "Dairy", "500 g", 41,
            "photo-1488477181946-6428a0291777"),
        item("Premium Curd", "Dairy", "1 kg", 78,
            "photo-1488477181946-6428a0291777"),
        item("Premium Curd", "Dairy", "2 kg", 151,
            "photo-1488477181946-6428a0291777"),
        item("Regular Paneer", "Dairy", "100 g", 48,
            "photo-1631452180519-c014fe946bc7"),
        item("Regular Paneer", "Dairy", "200 g", 90,
            "photo-1631452180519-c014fe946bc7"),
        item("Regular Paneer", "Dairy", "500 g", 220,
            "photo-1631452180519-c014fe946bc7"),
        item("Regular Paneer", "Dairy", "1 kg", 430,
            "photo-1631452180519-c014fe946bc7"),
        item("Regular Paneer", "Dairy", "2 kg", 850,
            "photo-1631452180519-c014fe946bc7"),
        item("Premium Paneer", "Dairy", "100 g", 52,
            "photo-1631452180519-c014fe946bc7"),
        item("Premium Paneer", "Dairy", "200 g", 97,
            "photo-1631452180519-c014fe946bc7"),
        item("Premium Paneer", "Dairy", "500 g", 238,
            "photo-1631452180519-c014fe946bc7"),
        item("Premium Paneer", "Dairy", "1 kg", 464,
            "photo-1631452180519-c014fe946bc7"),
        item("Premium Paneer", "Dairy", "2 kg", 918,
            "photo-1631452180519-c014fe946bc7"),
        item("Regular Eggs", "Eggs", "2 pieces", 18,
            "photo-1518569656558-1f25e69d93d7"),
        item("Regular Eggs", "Eggs", "6 pieces", 48,
            "photo-1518569656558-1f25e69d93d7"),
        item("Regular Eggs", "Eggs", "12 pieces", 92,
            "photo-1518569656558-1f25e69d93d7"),
        item("Regular Eggs", "Eggs", "18 pieces", 138,
            "photo-1518569656558-1f25e69d93d7"),
        item("Regular Eggs", "Eggs", "30 pieces", 225,
            "photo-1518569656558-1f25e69d93d7"),
        item("Premium Eggs", "Eggs", "2 pieces", 19,
            "photo-1518569656558-1f25e69d93d7"),
        item("Premium Eggs", "Eggs", "6 pieces", 52,
            "photo-1518569656558-1f25e69d93d7"),
        item("Premium Eggs", "Eggs", "12 pieces", 99,
            "photo-1518569656558-1f25e69d93d7"),
        item("Premium Eggs", "Eggs", "18 pieces", 149,
            "photo-1518569656558-1f25e69d93d7"),
        item("Premium Eggs", "Eggs", "30 pieces", 243,
            "photo-1518569656558-1f25e69d93d7"),
        item("Regular Maida", "Flour", "500 g", 28,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Regular Maida", "Flour", "1 kg", 55,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Regular Maida", "Flour", "2 kg", 105,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Regular Maida", "Flour", "5 kg", 255,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Regular Maida", "Flour", "10 kg", 500,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Premium Maida", "Flour", "500 g", 30,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Premium Maida", "Flour", "1 kg", 59,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Premium Maida", "Flour", "2 kg", 113,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Premium Maida", "Flour", "5 kg", 275,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Premium Maida", "Flour", "10 kg", 540,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Regular Ragi Flour", "Flour", "250 g", 25,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Regular Ragi Flour", "Flour", "500 g", 45,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Regular Ragi Flour", "Flour", "1 kg", 85,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Regular Ragi Flour", "Flour", "2 kg", 165,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Regular Ragi Flour", "Flour", "5 kg", 400,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Premium Ragi Flour", "Flour", "250 g", 27,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Premium Ragi Flour", "Flour", "500 g", 49,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Premium Ragi Flour", "Flour", "1 kg", 92,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Premium Ragi Flour", "Flour", "2 kg", 178,
            "photo-1574323347407-f5e1ad6d020b"),
        item("Premium Ragi Flour", "Flour", "5 kg", 432,
            "photo-1574323347407-f5e1ad6d020b")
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

        int totalNewProducts = 0;
        int totalDeactivatedExtras = 0;
        LocalDateTime now = LocalDateTime.now();
        final int perCityLimit = 200;

        // Keep exactly the first 200 catalogue entries per city. Deactivate
        // any older generated grocery entries beyond that cap.
        for (City city : CITIES) {
            List<String> retainedSkus = new ArrayList<>(perCityLimit);
            for (int i = 0; i < perCityLimit; i++) {
                retainedSkus.add("HEM-GROC-" + city.code() + "-"
                        + String.format("%03d", i + 1));
            }
            List<String> extraSkus = new ArrayList<>(
                    Math.max(0, ITEMS.size() - perCityLimit));
            for (int i = perCityLimit; i < ITEMS.size(); i++) {
                extraSkus.add("HEM-GROC-" + city.code() + "-"
                        + String.format("%03d", i + 1));
            }

            List<Product> extraProducts = productRepository.findBySkuIn(extraSkus);
            for (Product extra : extraProducts) {
                if (extra.isActive()) {
                    extra.setActive(false);
                    extra.setUpdatedAt(now);
                    totalDeactivatedExtras++;
                }
            }
            if (!extraProducts.isEmpty()) {
                productRepository.saveAll(extraProducts);
            }

            Set<String> existingSkus = new HashSet<>();
            productRepository.findBySkuIn(retainedSkus).forEach(product -> {
                if (product.getSku() != null) {
                    existingSkus.add(product.getSku());
                }
            });

            List<Product> cityProducts = new ArrayList<>();
            for (int i = 0; i < perCityLimit; i++) {

                Item item = ITEMS.get(i);
                String sku = retainedSkus.get(i);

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

                cityProducts.add(product);
            }

            if (!cityProducts.isEmpty()) {
                productRepository.saveAll(cityProducts);
                totalNewProducts += cityProducts.size();
            }
        }

        System.out.println(
            "HEMANTH grocery catalogue complete. "
            + "New sample listings added: " + totalNewProducts
        );

        System.out.println(
            "Configured catalogue size: "
            + (CITIES.size() * perCityLimit)
        );
    }
}
