
package in.stonedelivery.product;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class GroceryCatalogImportService implements CommandLineRunner {

    private static final String CATEGORY = "Grocery & Daily Needs";
    private static final int TARGET_PRODUCTS = 1000;

    private final ProductRepository repository;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    public GroceryCatalogImportService(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        // Import only when explicitly enabled.
        // Set grocery.import.enabled=true to run.
    }

    public int importProducts() throws Exception {

        Set<String> existingSkus = new HashSet<>();

        for (Product p : repository.findByActiveTrue()) {
            if (p.getSku() != null) {
                existingSkus.add(p.getSku());
            }
        }

        int imported = 0;
        int page = 1;

        while (imported < TARGET_PRODUCTS && page <= 20) {

            String url = UriComponentsBuilder
                    .fromHttpUrl("https://world.openfoodfacts.org/api/v2/search")
                    .queryParam("countries_tags_en", "india")
                    .queryParam("page", page)
                    .queryParam("page_size", 50)
                    .queryParam("fields",
                            "code,product_name,brands,quantity,image_front_url,categories")
                    .toUriString();

            HttpHeaders headers = new HttpHeaders();
            headers.set(
                    "User-Agent",
                    "HEMANTH-Grocery/1.0 (catalog import)");

            org.springframework.http.HttpEntity<Void> request =
                    new org.springframework.http.HttpEntity<>(headers);

            String body = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.GET,
                    request,
                    String.class
            ).getBody();

            if (body == null || body.isBlank()) {
                break;
            }

            JsonNode products = mapper.readTree(body).path("products");

            if (!products.isArray() || products.isEmpty()) {
                break;
            }

            for (JsonNode item : products) {

                String name = text(item, "product_name");
                String code = text(item, "code");
                String image = text(item, "image_front_url");
                String brand = text(item, "brands");

                String sku = "OFF-" + code;

                if (name.isBlank()
                        || code.isBlank()
                        || image.isBlank()
                        || existingSkus.contains(sku)) {
                    continue;
                }

                Product p = new Product();

                p.setName(name.trim());

                p.setDescription(
                        "Product information imported from Open Food Facts. "
                        + "Seller must verify details before sale.");

                p.setSize(
                        valueOr(
                                text(item, "quantity"),
                                "Pack size not verified"));

                p.setBrand(brand);
                p.setSku(sku);
                p.setManufacturer(brand);
                p.setCategory(CATEGORY);
                p.setSubcategory("Imported products");
                p.setProductType("Grocery");
                p.setUnit("Pack");

                // Imported products are not approved for sale.
                p.setPrice(0);
                p.setMrp(0);
                p.setStock(0);
                p.setActive(true);
                p.setDeliveryAvailable(false);
                p.setMinimumOrder(1);

                p.setImages(new ArrayList<>(List.of(image)));

                p.setSellerType("PENDING_SELLER_VERIFICATION");

                List<String> keywords = new ArrayList<>();

                if (!name.isBlank()) {
                    keywords.add(name.trim());
                }

                if (!brand.isBlank()) {
                    keywords.add(brand.trim());
                }

                p.setSearchKeywords(keywords);

                LocalDateTime now = LocalDateTime.now();

                p.setCreatedAt(now);
                p.setUpdatedAt(now);

                repository.save(p);

                existingSkus.add(sku);
                imported++;

                if (imported >= TARGET_PRODUCTS) {
                    break;
                }
            }

            page++;
        }

        return imported;
    }

    private String text(JsonNode node, String field) {

        JsonNode value = node.path(field);

        return value.isMissingNode() || value.isNull()
                ? ""
                : value.asText("").trim();
    }

    private String valueOr(String value, String fallback) {

        return value == null || value.isBlank()
                ? fallback
                : value;
    }
}
